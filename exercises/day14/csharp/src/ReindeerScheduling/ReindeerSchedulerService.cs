using System.Diagnostics;

namespace ChristmasTown.Scheduling;

/// <summary>
/// High-level service orchestrating the reindeer scheduling operation.
/// </summary>
/// <remarks>
/// Coordinates the various scheduling components (factory, calculator,
/// assigner) to produce a final sleigh formation.
/// </remarks>
public class ReindeerSchedulerService
{
    private readonly ISleighPositionAssigner _positionAssigner;
    // Nobody listens to these events yet, kept in case we need it.
    private readonly SchedulingEventPublisher _eventPublisher;

    /// <summary>Initializes the service with default components.</summary>
    public ReindeerSchedulerService()
        : this(new DefaultSleighPositionAssigner(), new SchedulingEventPublisher())
    {
    }

    /// <summary>Initializes the service with custom components.</summary>
    public ReindeerSchedulerService(ISleighPositionAssigner? positionAssigner, SchedulingEventPublisher eventPublisher)
    {
        _positionAssigner = positionAssigner ?? throw new ArgumentException("PositionAssigner must not be null");
        _eventPublisher = eventPublisher;
    }

    /// <summary>Schedules the standard team of nine reindeer.</summary>
    public SchedulingResult ScheduleStandardTeam()
    {
        Trace.TraceInformation("Scheduling standard reindeer team...");
        var team = ReindeerFactory.CreateStandardTeam();
        return DoSchedule(team);
    }

    /// <summary>Schedules a custom list of reindeer.</summary>
    public SchedulingResult ScheduleTeam(IReadOnlyList<IReindeer>? reindeer)
    {
        Trace.TraceInformation("Scheduling custom team of size: " + (reindeer?.Count ?? 0));
        return DoSchedule(reindeer);
    }

    private SchedulingResult DoSchedule(IReadOnlyList<IReindeer>? reindeer)
    {
        try
        {
            var formation = _positionAssigner.AssignPositions(reindeer);
            var result = SchedulingResult.Success(formation);
            _eventPublisher.Publish(new SchedulingEvent(SchedulingEventType.Success, formation));
            Trace.TraceInformation("Scheduling completed successfully. Formation size: " + formation.Count);
            return result;
        }
        catch (ReindeerSchedulingException e)
        {
            Trace.TraceWarning("Scheduling failed: " + e.Message);
            _eventPublisher.Publish(new SchedulingEvent(SchedulingEventType.Failed, null));
            return SchedulingResult.Failure(e.Message);
        }
    }
}
