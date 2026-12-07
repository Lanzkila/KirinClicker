namespace KirinClicker.WindowsApp.Game;
public sealed record ClickerGameState
{
    public const long BaseUpgradeCost = 50;
    private ClickerGameState(long coins, int tapPower)
    {
        Coins = coins;
        TapPower = tapPower;
    }
    public long Coins { get; }
    public int TapPower { get; }
    public long UpgradeCost => TapPower > long.MaxValue / BaseUpgradeCost ? long.MaxValue : BaseUpgradeCost * TapPower;
    public static ClickerGameState CreateNew() => new(0, 1);
    public static ClickerGameState Restore(long coins, int tapPower) => new(Math.Max(0, coins), Math.Max(1, tapPower));

    public bool TryTap(out ClickerGameState next)
    {
        if (Coins > long.MaxValue - TapPower)
        {
            next = this;
            return false;
        }
        next = new ClickerGameState(Coins + TapPower, TapPower);
        return true;
    }

    public bool TryUpgrade(out ClickerGameState next)
    {
        var cost = UpgradeCost;
        if (Coins < cost || TapPower == int.MaxValue)
        {
            next = this;
            return false;
        }
        next = new ClickerGameState(Coins - cost, TapPower + 1);
        return true;
    }
}
