public record Elf(string Name, string Workshop, Role Role, Shift Shift);
public record Workshop(string Name, WorkshopKind Kind, int CapacityLitres);
public enum Role { Craftsperson, Apprentice }
public enum Shift { Day, Night }
public enum WorkshopKind { Assembly, Forge, Packing }
