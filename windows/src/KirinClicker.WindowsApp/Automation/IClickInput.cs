namespace KirinClicker.WindowsApp.Automation;
public interface IClickInput
{
    void Click(ClickSettings settings);
    ScreenPoint GetCursorPosition();
}
public readonly record struct ScreenPoint(int X, int Y);
