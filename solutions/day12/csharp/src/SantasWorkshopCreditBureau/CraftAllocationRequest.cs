namespace SantasWorkshopCreditBureau;

public record CraftAllocationRequest(
    string ElfName,
    string Project,
    decimal RequestedBudget,
    int YearsOfService,
    int DeliveredProjectsLastYear,
    int LateDeliveriesLastYear
);