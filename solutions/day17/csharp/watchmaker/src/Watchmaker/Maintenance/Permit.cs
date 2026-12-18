namespace Town.Maintenance;

public sealed record Permit(Station Station, DateTimeOffset Issued, DateTimeOffset Expires)
{
    internal bool Valid(DateTimeOffset at) => at < Expires;
}
