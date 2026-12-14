# C# port

Prerequisites:
- .NET 10 SDK

From `exercises/day15/csharp/`:

```powershell
dotnet test XmasTown.sln
dotnet run --project src/XmasTown.Api
```

The demo API exposes `POST /distribution`, for example:

```json
{"availableLitres":30}
```
