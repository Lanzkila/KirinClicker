using Xunit;
using KirinClicker.WindowsApp.Automation;
namespace KirinClicker.Windows.Tests;
public sealed class ClickSettingsTests
{
    [Theory]
    [InlineData(50)]
    [InlineData(500)]
    [InlineData(60_000)]
    public void Validate_AcceptsSupportedIntervals(int interval)
    {
        var settings = new ClickSettings(interval, MouseButton.Left, false, 0, 0);
        settings.Validate();
    }

    [Theory]
    [InlineData(0)]
    [InlineData(49)]
    [InlineData(60_001)]
    public void Validate_RejectsIntervalsOutsideSupportedRange(int interval)
    {
        var settings = new ClickSettings(interval, MouseButton.Left, false, 0, 0);
        Assert.Throws<ArgumentOutOfRangeException>(settings.Validate);
    }

    [Fact]
    public void Validate_AcceptsNegativeCoordinatesForLeftHandMonitor()
    {
        var settings = new ClickSettings(500, MouseButton.Middle, true, -1920, 120);
        settings.Validate();
    }
}
