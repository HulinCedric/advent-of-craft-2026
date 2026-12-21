using XmasTown.Water.Simulation;

var nights = args.Length > 0 ? int.Parse(args[0]) : 10_000;
WinterSimulation.Run(nights);
