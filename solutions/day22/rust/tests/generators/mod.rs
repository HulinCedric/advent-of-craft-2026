//! What proptest can hand to a property: use these strategies in `proptest!`, as `name in strategy()`.
#![allow(dead_code)]

use std::fmt::Debug;

use proptest::prelude::*;
use proptest::strategy::{NewTree, ValueTree};
use proptest::test_runner::TestRunner;
use water_network::{AllocationProposal, Consumer, Priority, Reading, WaterNetwork};

/// From 0 to 20,000 litres.
pub fn reservoirs() -> impl Strategy<Value = u32> {
    Shrinking::new(0..=20_000u32, shrink_litres)
}

/// One proposal per consumer, any quantity, any priority.
pub fn proposals() -> impl Strategy<Value = Vec<AllocationProposal>> {
    let all = (
        proposal(Consumer::Homes),
        proposal(Consumer::Repairs),
        proposal(Consumer::Factory),
        proposal(Consumer::AiCooling),
    )
        .prop_map(|(homes, repairs, factory, cooling)| vec![homes, repairs, factory, cooling]);
    Shrinking::new(all, shrink_proposals)
}

/// A whole night in town: a reservoir and last night's meters.
pub fn networks() -> impl Strategy<Value = WaterNetwork> {
    let network = (
        0..=20_000u32,
        reading(Consumer::Homes),
        reading(Consumer::Repairs),
        reading(Consumer::Factory),
        reading(Consumer::AiCooling),
    )
        .prop_map(|(reservoir, homes, repairs, factory, cooling)| {
            WaterNetwork::new(reservoir, vec![homes, repairs, factory, cooling])
        });
    Shrinking::new(network, shrink_network)
}

/// Any of the four priorities.
pub fn priorities() -> impl Strategy<Value = Priority> {
    proptest::sample::select(Priority::ALL.to_vec())
}

fn proposal(consumer: Consumer) -> impl Strategy<Value = AllocationProposal> {
    (litres(), priorities())
        .prop_map(move |(litres, priority)| AllocationProposal::new(consumer, litres, priority))
}

fn reading(consumer: Consumer) -> impl Strategy<Value = Reading> {
    litres().prop_map(move |litres| Reading::new(consumer, litres))
}

fn litres() -> impl Strategy<Value = u32> {
    0..=10_000u32
}

// ---- Shrinking: halve every quantity at once, then lower one quantity at a time ------------------

fn shrink_litres(litres: &u32) -> Vec<u32> {
    smaller(*litres)
}

#[allow(clippy::ptr_arg)]
fn shrink_proposals(proposals: &Vec<AllocationProposal>) -> Vec<Vec<AllocationProposal>> {
    shrink_each(
        proposals,
        |proposal| AllocationProposal {
            requested_litres: proposal.requested_litres / 2,
            ..*proposal
        },
        |proposal| {
            smaller(proposal.requested_litres)
                .into_iter()
                .map(|litres| AllocationProposal {
                    requested_litres: litres,
                    ..*proposal
                })
                .collect()
        },
    )
}

fn shrink_network(network: &WaterNetwork) -> Vec<WaterNetwork> {
    let fewer_litres = smaller(network.reservoir_litres)
        .into_iter()
        .map(|litres| WaterNetwork::new(litres, network.readings.clone()));
    let smaller_meters = shrink_each(
        &network.readings,
        |reading| Reading::new(reading.consumer, reading.litres / 2),
        |reading| {
            smaller(reading.litres)
                .into_iter()
                .map(|litres| Reading::new(reading.consumer, litres))
                .collect()
        },
    )
    .into_iter()
    .map(|readings| WaterNetwork::new(network.reservoir_litres, readings));
    fewer_litres.chain(smaller_meters).collect()
}

fn smaller(litres: u32) -> Vec<u32> {
    std::iter::successors(Some(litres), |step| Some(step / 2))
        .take_while(|step| *step > 0)
        .map(|step| litres - step)
        .collect()
}

fn shrink_each<T: Clone + PartialEq>(
    all: &[T],
    halved: impl Fn(&T) -> T,
    smaller: impl Fn(&T) -> Vec<T>,
) -> Vec<Vec<T>> {
    let mut candidates = Vec::new();
    let all_halved: Vec<T> = all.iter().map(&halved).collect();
    if all_halved != all {
        candidates.push(all_halved);
    }
    for (index, item) in all.iter().enumerate() {
        for candidate in smaller(item) {
            let mut changed = all.to_vec();
            changed[index] = candidate;
            candidates.push(changed);
        }
    }
    candidates
}

#[derive(Debug)]
struct Shrinking<S, T> {
    generate: S,
    shrink: fn(&T) -> Vec<T>,
}

impl<S, T> Shrinking<S, T> {
    fn new(generate: S, shrink: fn(&T) -> Vec<T>) -> Self {
        Self { generate, shrink }
    }
}

impl<S: Strategy<Value = T>, T: Clone + Debug> Strategy for Shrinking<S, T> {
    type Tree = Greedy<T>;
    type Value = T;

    fn new_tree(&self, runner: &mut TestRunner) -> NewTree<Self> {
        let value = self.generate.new_tree(runner)?.current();
        Ok(Greedy {
            candidates: (self.shrink)(&value),
            current: value,
            next: 0,
            trying: None,
            shrink: self.shrink,
        })
    }
}

#[derive(Debug)]
struct Greedy<T> {
    current: T,
    candidates: Vec<T>,
    next: usize,
    trying: Option<T>,
    shrink: fn(&T) -> Vec<T>,
}

impl<T> Greedy<T> {
    fn try_next(&mut self) -> bool
    where
        T: Clone,
    {
        self.trying = self.candidates.get(self.next).cloned();
        self.next += 1;
        self.trying.is_some()
    }
}

impl<T: Clone + Debug> ValueTree for Greedy<T> {
    type Value = T;

    fn current(&self) -> T {
        self.trying.clone().unwrap_or_else(|| self.current.clone())
    }

    fn simplify(&mut self) -> bool {
        if let Some(still_failing) = self.trying.take() {
            self.candidates = (self.shrink)(&still_failing);
            self.current = still_failing;
            self.next = 0;
        }
        self.try_next()
    }

    fn complicate(&mut self) -> bool {
        if !self.try_next() {
            self.trying = None;
        }
        true
    }
}
