namespace XmasTown.Delivery;

public class Gift
{
    private string _id;
    private string _name;
    private int _weightInGrams;
    private bool _isDigital;

    public Gift(string id, string name, int weightInGrams, bool digital)
    {
        _id = id;
        _name = name;
        _weightInGrams = weightInGrams;
        _isDigital = digital;
    }

    public string Id
    {
        get { return _id; }
        set { _id = value; }
    }

    public string Name
    {
        get { return _name; }
        set { _name = value; }
    }

    public int WeightInGrams
    {
        get { return _weightInGrams; }
        set { _weightInGrams = value; }
    }

    public bool IsDigital
    {
        get { return _isDigital; }
        set { _isDigital = value; }
    }

    public override bool Equals(object obj)
    {
        if (ReferenceEquals(this, obj)) return true;
        if (obj is not Gift other) return false;
        return _weightInGrams == other._weightInGrams && _isDigital == other._isDigital
            && _id == other._id && _name == other._name;
    }

    public override int GetHashCode()
    {
        return HashCode.Combine(_id, _name, _weightInGrams, _isDigital);
    }

    public override string ToString()
    {
        return "Gift{Id='" + _id + "', Name='" + _name + "', WeightInGrams=" + _weightInGrams + ", IsDigital=" + _isDigital + "}";
    }
}
