using System.Diagnostics;

namespace ChristmasTown.Scheduling;

/// <summary>
/// Publishes scheduling events to registered listeners.
/// </summary>
/// <remarks>
/// Thread-safe event distribution mechanism for the scheduling domain.
/// Not used at the moment: no listener is registered anywhere in the application.
/// Kept in case we need it.
/// </remarks>
public class SchedulingEventPublisher
{
    private readonly object _sync = new();
    private readonly List<ISchedulingEventListener> _listeners = new();

    /// <summary>Registers a listener for scheduling events.</summary>
    public void RegisterListener(ISchedulingEventListener? listener)
    {
        if (listener is null)
        {
            throw new ArgumentException("Listener must not be null");
        }
        lock (_sync)
        {
            _listeners.Add(listener);
        }
    }

    /// <summary>Unregisters a listener.</summary>
    public void UnregisterListener(ISchedulingEventListener listener)
    {
        lock (_sync)
        {
            _listeners.Remove(listener);
        }
    }

    /// <summary>Publishes an event to all registered listeners.</summary>
    public void Publish(SchedulingEvent schedulingEvent)
    {
        Trace.WriteLine("Publishing event: " + schedulingEvent);
        ISchedulingEventListener[] snapshot;
        lock (_sync)
        {
            snapshot = _listeners.ToArray();
        }
        foreach (var listener in snapshot)
        {
            try
            {
                listener.OnEvent(schedulingEvent);
            }
            catch (Exception e)
            {
                Trace.TraceWarning("Listener failed to handle event: " + e.Message);
            }
        }
    }
}
