using Xunit;
using KirinClicker.WindowsApp.Game;
namespace KirinClicker.Windows.Tests;
public sealed class ClickerGameStateTests
{
    [Fact]
    public void TryTap_AddsCurrentTapPower()
    {
        var state = ClickerGameState.Restore(10, 3);
        Assert.True(state.TryTap(out var next));
        Assert.Equal(13, next.Coins);
        Assert.Equal(3, next.TapPower);
        Assert.Equal(10, state.Coins);
    }

    [Fact]
    public void TryTap_RejectsOverflow()
    {
        var state = ClickerGameState.Restore(long.MaxValue, 2);
        Assert.False(state.TryTap(out var next));
        Assert.Equal(state, next);
    }

    [Fact]
    public void TryUpgrade_DeductsCoinsAndIncreasesPowerAtomically()
    {
        var state = ClickerGameState.Restore(150, 2);
        Assert.True(state.TryUpgrade(out var next));
        Assert.Equal(50, next.Coins);
        Assert.Equal(3, next.TapPower);
        Assert.Equal(150, state.Coins);
        Assert.Equal(2, state.TapPower);
    }

    [Fact]
    public void TryUpgrade_DoesNotChangeStateWhenFundsAreInsufficient()
    {
        var state = ClickerGameState.Restore(99, 2);
        Assert.False(state.TryUpgrade(out var next));
        Assert.Equal(state, next);
    }

    [Fact]
    public void Restore_SanitizesNegativePersistedValues()
    {
        var state = ClickerGameState.Restore(-20, 0);
        Assert.Equal(0, state.Coins);
        Assert.Equal(1, state.TapPower);
    }
}
