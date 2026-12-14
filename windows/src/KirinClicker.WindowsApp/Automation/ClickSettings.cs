namespace KirinClicker.WindowsApp.Automation;
public sealed record ClickSettings(int IntervalMs, MouseButton Button, bool UseFixedPosition, int X, int Y)
{
    public const int MinimumIntervalMs = 50;
    public const int MaximumIntervalMs = 60_000;
    public void Validate()
    {
        if (IntervalMs is < MinimumIntervalMs or > MaximumIntervalMs)
            throw new ArgumentOutOfRangeException(nameof(IntervalMs), $"Interval must be between {MinimumIntervalMs} and {MaximumIntervalMs} milliseconds.");
        if (!Enum.IsDefined(Button))
            throw new ArgumentOutOfRangeException(nameof(Button), "The selected mouse button is not supported.");
    }
}
