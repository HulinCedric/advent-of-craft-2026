using ArchUnitNET.Domain;
using ArchUnitNET.Fluent;
using ArchUnitNET.Loader;
using ArchUnitNET.xUnit;
using XmasTown.Dashboard.Adapters;
using XmasTown.Dashboard.Domain;
using XmasTown.WaterDistribution.Application;
using XmasTown.WaterDistribution.Domain;
using XmasTown.WaterDistribution.Interface;
using XmasTown.WaterDistribution.Persistence;
using XmasTown.WaterDistribution.ValveHandler;
using static ArchUnitNET.Fluent.ArchRuleDefinition;

namespace XmasTown.Tests;

public sealed class ArchitectureTests
{
    private static readonly Architecture Architecture = new ArchLoader()
        .LoadAssemblies(
            typeof(WaterZone).Assembly,
            typeof(DistributeWaterService).Assembly,
            typeof(DistributionEndpoint).Assembly,
            typeof(SqlZoneRepository).Assembly,
            typeof(ConsoleValveHandler).Assembly,
            typeof(AllocationNotificationPolicy).Assembly,
            typeof(ConsoleDashboardNotifier).Assembly)
        .Build();

    private static readonly IObjectProvider<IType> WaterDomain = Layer(
        "XmasTown.WaterDistribution.Domain", "Water distribution domain");

    private static readonly IObjectProvider<IType> WaterApplication = Layer(
        "XmasTown.WaterDistribution.Application", "Water distribution application");

    private static readonly IObjectProvider<IType> WaterPrimaryAdapters = Layer(
        "XmasTown.WaterDistribution.Interface", "Water distribution primary adapters");

    private static readonly IObjectProvider<IType> WaterPersistence = Layer(
        "XmasTown.WaterDistribution.Persistence", "Water distribution persistence");

    private static readonly IObjectProvider<IType> WaterValveHandler = Layer(
        "XmasTown.WaterDistribution.ValveHandler", "Water distribution valve handler");

    private static readonly IObjectProvider<IType> WaterDistribution = Layer(
        "XmasTown.WaterDistribution", "Water distribution context");

    private static readonly IObjectProvider<IType> DashboardDomain = Layer(
        "XmasTown.Dashboard.Domain", "Dashboard domain");

    private static readonly IObjectProvider<IType> DashboardContext = Layer(
        "XmasTown.Dashboard", "Dashboard context");

    [Fact]
    public void Water_domain_depends_on_no_other_layer() =>
        Types().That().Are(WaterDomain)
            .Should().NotDependOnAny(WaterApplication)
            .AndShould().NotDependOnAny(WaterPrimaryAdapters)
            .AndShould().NotDependOnAny(WaterPersistence)
            .AndShould().NotDependOnAny(WaterValveHandler)
            .Check(Architecture);

    [Fact]
    public void Water_application_does_not_depend_on_adapters() =>
        Types().That().Are(WaterApplication)
            .Should().NotDependOnAny(WaterPrimaryAdapters)
            .AndShould().NotDependOnAny(WaterPersistence)
            .AndShould().NotDependOnAny(WaterValveHandler)
            .Check(Architecture);

    [Fact]
    public void Water_primary_adapters_do_not_depend_on_secondary_adapters() =>
        Types().That().Are(WaterPrimaryAdapters)
            .Should().NotDependOnAny(WaterPersistence)
            .AndShould().NotDependOnAny(WaterValveHandler)
            .Check(Architecture);

    [Fact]
    public void Water_secondary_adapters_do_not_depend_on_primary_adapters() =>
        Types().That().Are(WaterPersistence).Or().Are(WaterValveHandler)
            .Should().NotDependOnAny(WaterPrimaryAdapters)
            .Check(Architecture);

    [Fact]
    public void Dashboard_domain_does_not_depend_on_water_distribution() =>
        Types().That().Are(DashboardDomain)
            .Should().NotDependOnAny(WaterDistribution)
            .Check(Architecture);

    [Fact]
    public void Water_distribution_does_not_depend_on_dashboard() =>
        Types().That().Are(WaterDistribution)
            .Should().NotDependOnAny(DashboardContext)
            .Check(Architecture);

    private static IObjectProvider<IType> Layer(string @namespace, string description) =>
        Types().That().ResideInNamespaceMatching($@"^{@namespace.Replace(".", @"\.")}(\..+)?$")
            .As(description);
}
