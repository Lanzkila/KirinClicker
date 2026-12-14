using System.ComponentModel;
using System.Runtime.InteropServices;
namespace KirinClicker.WindowsApp.Automation;
public sealed class Win32MouseInput : IClickInput
{
    private const uint InputMouse = 0;
    private const uint LeftDown = 0x0002;
    private const uint LeftUp = 0x0004;
    private const uint RightDown = 0x0008;
    private const uint RightUp = 0x0010;
    private const uint MiddleDown = 0x0020;
    private const uint MiddleUp = 0x0040;

    public void Click(ClickSettings settings)
    {
        ArgumentNullException.ThrowIfNull(settings);
        settings.Validate();
        if (settings.UseFixedPosition && !SetCursorPos(settings.X, settings.Y))
            throw new Win32Exception(Marshal.GetLastWin32Error(), "Windows could not move the cursor to the selected screen position.");

        var (down, up) = settings.Button switch
        {
            MouseButton.Left => (LeftDown, LeftUp),
            MouseButton.Right => (RightDown, RightUp),
            MouseButton.Middle => (MiddleDown, MiddleUp),
            _ => throw new ArgumentOutOfRangeException(nameof(settings), "Unsupported mouse button.")
        };
        var inputs = new[] { CreateMouseInput(down), CreateMouseInput(up) };
        var inserted = SendInput((uint)inputs.Length, inputs, Marshal.SizeOf<Input>());
        if (inserted != inputs.Length)
            throw new Win32Exception(Marshal.GetLastWin32Error(), "Windows rejected the mouse input. The target may have a higher integrity level or block injected input.");
    }

    public ScreenPoint GetCursorPosition()
    {
        if (!GetCursorPos(out var point))
            throw new Win32Exception(Marshal.GetLastWin32Error(), "Windows could not read the current cursor position.");
        return new ScreenPoint(point.X, point.Y);
    }

    private static Input CreateMouseInput(uint flags) => new()
    {
        Type = InputMouse,
        Data = new InputUnion
        {
            Mouse = new MouseInputData { Flags = flags }
        }
    };

    [DllImport("user32.dll", SetLastError = true)]
    private static extern uint SendInput(uint inputCount, [In] Input[] inputs, int inputSize);
    [DllImport("user32.dll", SetLastError = true)]
    [return: MarshalAs(UnmanagedType.Bool)]
    private static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll", SetLastError = true)]
    [return: MarshalAs(UnmanagedType.Bool)]
    private static extern bool GetCursorPos(out NativePoint point);

    [StructLayout(LayoutKind.Sequential)]
    private struct Input { public uint Type; public InputUnion Data; }
    [StructLayout(LayoutKind.Explicit)]
    private struct InputUnion { [FieldOffset(0)] public MouseInputData Mouse; }
    [StructLayout(LayoutKind.Sequential)]
    private struct MouseInputData
    {
        public int X;
        public int Y;
        public uint MouseData;
        public uint Flags;
        public uint Time;
        public nint ExtraInfo;
    }
    [StructLayout(LayoutKind.Sequential)]
    private struct NativePoint { public int X; public int Y; }
}
