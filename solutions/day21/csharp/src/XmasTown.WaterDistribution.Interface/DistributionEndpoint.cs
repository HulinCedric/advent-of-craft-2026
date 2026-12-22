using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Http;
using Microsoft.AspNetCore.Routing;
using XmasTown.WaterDistribution.Application;
using XmasTown.WaterDistribution.Application.PrimaryPorts;

namespace XmasTown.WaterDistribution.Interface;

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
