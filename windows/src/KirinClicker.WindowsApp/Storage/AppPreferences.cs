namespace KirinClicker.WindowsApp.Storage;
public sealed record AppPreferences
{
    public int IntervalMs { get; init; } = 500;
    public string MouseButton { get; init; } = "Left";
    public bool UseFixedPosition { get; init; }
    public int X { get; init; }
    public int Y { get; init; }
    public long Coins { get; init; }
    public int TapPower { get; init; } = 1;
}
