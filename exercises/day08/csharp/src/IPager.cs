namespace ChristmasTown.LeakAlerts;

public interface IPager
{
    void Send(string apiKey, Alert alert);
}
