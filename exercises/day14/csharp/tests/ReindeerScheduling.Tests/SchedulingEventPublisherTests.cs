namespace ChristmasTown.Scheduling;

public class SchedulingEventPublisherTests
{
    private readonly SchedulingEventPublisher _publisher = new();
    private readonly RecordingListener _received = new();

    [Fact]
    public void ShouldDeliverEventToRegisteredListener()
    {
        _publisher.RegisterListener(_received);
        var schedulingEvent = new SchedulingEvent(SchedulingEventType.Success, []);

        _publisher.Publish(schedulingEvent);

        Assert.Equal([schedulingEvent], _received.Events);
    }

    [Fact]
    public void ShouldDeliverEventToEveryListener()
    {
        var other = new RecordingListener();
        _publisher.RegisterListener(_received);
        _publisher.RegisterListener(other);

        _publisher.Publish(new SchedulingEvent(SchedulingEventType.Success, []));

        Assert.Single(_received.Events);
        Assert.Single(other.Events);
    }

    [Fact]
    public void ShouldKeepDeliveringWhenOneListenerFails()
    {
        _publisher.RegisterListener(new FailingListener());
        _publisher.RegisterListener(_received);

        _publisher.Publish(new SchedulingEvent(SchedulingEventType.Failed, null));

        Assert.Single(_received.Events);
    }

    [Fact]
    public void ShouldPublishWithoutListeners()
    {
        _publisher.Publish(new SchedulingEvent(SchedulingEventType.Started, null));
        Assert.Empty(_received.Events);
    }

    private sealed class RecordingListener : ISchedulingEventListener
    {
        public List<SchedulingEvent> Events { get; } = new();

        public void OnEvent(SchedulingEvent schedulingEvent) => Events.Add(schedulingEvent);
    }

    private sealed class FailingListener : ISchedulingEventListener
    {
        public void OnEvent(SchedulingEvent schedulingEvent) => throw new InvalidOperationException("listener down");
    }
}
