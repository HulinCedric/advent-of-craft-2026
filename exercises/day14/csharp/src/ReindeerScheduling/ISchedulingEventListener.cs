namespace ChristmasTown.Scheduling;

/// <summary>
/// Listener interface for scheduling events.
/// </summary>
public interface ISchedulingEventListener
{
    /// <summary>Handles a scheduling event.</summary>
    void OnEvent(SchedulingEvent schedulingEvent);
}
