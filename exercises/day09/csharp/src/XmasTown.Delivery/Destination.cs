namespace XmasTown.Delivery;

public class Destination
{
    private string _city;
    private int _distanceKm;
    private bool _crossesSea;
    private bool _crossesOcean;

    public Destination(string city, int distanceKm, bool crossesSea, bool crossesOcean)
    {
        _city = city;
        _distanceKm = distanceKm;
        _crossesSea = crossesSea;
        _crossesOcean = crossesOcean;
    }

    public string City
    {
        get { return _city; }
        set { _city = value; }
    }

    public int DistanceKm
    {
        get { return _distanceKm; }
        set { _distanceKm = value; }
    }

    public bool CrossesSea
    {
        get { return _crossesSea; }
        set { _crossesSea = value; }
    }

    public bool CrossesOcean
    {
        get { return _crossesOcean; }
        set { _crossesOcean = value; }
    }

    public bool IsNear()
    {
        return _distanceKm < 500;
    }

    public override bool Equals(object obj)
    {
        if (ReferenceEquals(this, obj)) return true;
        if (obj is not Destination other) return false;
        return _distanceKm == other._distanceKm && _crossesSea == other._crossesSea
            && _crossesOcean == other._crossesOcean && _city == other._city;
    }

    public override int GetHashCode()
    {
        return HashCode.Combine(_city, _distanceKm, _crossesSea, _crossesOcean);
    }
}
