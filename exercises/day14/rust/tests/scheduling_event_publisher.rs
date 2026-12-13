use std::sync::{Arc, Mutex};

use reindeer_scheduling::scheduling_event::{EventType, SchedulingEvent};
use reindeer_scheduling::scheduling_event_listener::SchedulingEventListener;
use reindeer_scheduling::scheduling_event_publisher::SchedulingEventPublisher;

fn recorder(store: &Arc<Mutex<Vec<EventType>>>) -> SchedulingEventListener {
    let store = Arc::clone(store);
    Box::new(move |event| {
        store.lock().unwrap().push(event.event_type);
        Ok(())
    })
}

#[test]
fn should_deliver_event_to_registered_listener() {
    let publisher = SchedulingEventPublisher::new();
    let received = Arc::new(Mutex::new(Vec::new()));
    publisher.register_listener(Some(recorder(&received))).unwrap();
    publisher.publish(&SchedulingEvent::new(EventType::Success, None));
    assert_eq!(*received.lock().unwrap(), [EventType::Success]);
}

#[test]
fn should_deliver_event_to_every_listener() {
    let publisher = SchedulingEventPublisher::new();
    let received = Arc::new(Mutex::new(Vec::new()));
    let other = Arc::new(Mutex::new(Vec::new()));
    publisher.register_listener(Some(recorder(&received))).unwrap();
    publisher.register_listener(Some(recorder(&other))).unwrap();
    publisher.publish(&SchedulingEvent::new(EventType::Success, None));
    assert_eq!(received.lock().unwrap().len(), 1);
    assert_eq!(other.lock().unwrap().len(), 1);
}

#[test]
fn should_keep_delivering_when_one_listener_fails() {
    let publisher = SchedulingEventPublisher::new();
    let received = Arc::new(Mutex::new(Vec::new()));
    publisher.register_listener(Some(Box::new(|_| Err("listener down".to_string())))).unwrap();
    publisher.register_listener(Some(recorder(&received))).unwrap();
    publisher.publish(&SchedulingEvent::new(EventType::Failed, None));
    assert_eq!(received.lock().unwrap().len(), 1);
}

#[test]
fn should_publish_without_listeners() {
    let publisher = SchedulingEventPublisher::new();
    let received: Arc<Mutex<Vec<EventType>>> = Arc::new(Mutex::new(Vec::new()));
    publisher.publish(&SchedulingEvent::new(EventType::Started, None));
    assert!(received.lock().unwrap().is_empty());
}
