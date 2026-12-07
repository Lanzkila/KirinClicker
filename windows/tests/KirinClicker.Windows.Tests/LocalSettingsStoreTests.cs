using Xunit;
using KirinClicker.WindowsApp.Storage;
namespace KirinClicker.Windows.Tests;
public sealed class LocalSettingsStoreTests
{
    [Fact]
    public async Task SaveAndLoad_RoundTripsPreferences()
    {
        var folder = Path.Combine(Path.GetTempPath(), "KirinClickerTests", Guid.NewGuid().ToString("N"));
        var path = Path.Combine(folder, "settings.json");
        var store = new LocalSettingsStore(path);
        var expected = new AppPreferences
        {
            IntervalMs = 750,
            MouseButton = "Middle",
            UseFixedPosition = true,
            X = -120,
            Y = 240,
            Coins = 900,
            TapPower = 4
        };

        try
        {
            await store.SaveAsync(expected);
            var actual = await store.LoadAsync();
            Assert.Equal(expected, actual);
        }
        finally
        {
            if (Directory.Exists(folder))
                Directory.Delete(folder, recursive: true);
        }
    }
}
