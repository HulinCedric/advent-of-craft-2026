using XmasTown.Application;
using XmasTown.Application.Ports;

namespace XmasTown.Api.PrimaryAdapters;

public static class DistributionEndpoint
{
    public static IEndpointRouteBuilder MapDistribution(this IEndpointRouteBuilder endpoints)
    {
        endpoints.MapPost("/distribution", async (
            DistributionRequest request,
            IDistributeWater useCase,
            CancellationToken cancellationToken) =>
        {
            var allocations = await useCase.ExecuteAsync(request, cancellationToken);
            return Results.Ok(allocations);
        });

        return endpoints;
    }
}
