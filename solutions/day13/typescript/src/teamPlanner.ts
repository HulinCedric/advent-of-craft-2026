import type { Reindeer } from "./reindeer.ts";
import type { ReindeerFitness } from "./reindeerFitness.ts";

export const TEAM_SIZE = 9;

export class TeamPlanner {
  private readonly fitness: ReindeerFitness;

  constructor(fitness: ReindeerFitness) {
    this.fitness = fitness;
  }

  harness(stable: Reindeer[]): Reindeer[] {
    const team = stable
      .filter((reindeer) => this.fitness.canFly(reindeer))
      .slice(0, TEAM_SIZE);
    if (team.length < TEAM_SIZE) {
      throw new Error(`Not enough reindeer to harness: ${team.length} of ${TEAM_SIZE}`);
    }
    return team;
  }
}
