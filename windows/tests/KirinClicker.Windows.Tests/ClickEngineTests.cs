using Xunit;
using KirinClicker.WindowsApp.Automation;
namespace KirinClicker.Windows.Tests;
public sealed class ClickEngineTests
{
    [Fact]
    public async Task Start_InvokesInputAndStopCancelsTheLoop()
    {
        var input = new CountingClickInput();
        await using var engine = new ClickEngine(input);
        var firstClick = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);
        engine.Clicked += _ => firstClick.TrySetResult();

        engine.Start(new ClickSettings(10_000, MouseButton.Left, false, 0, 0));
        await firstClick.Task.WaitAsync(TimeSpan.FromSeconds(5));
        await engine.StopAsync();

        Assert.Equal(1, input.Count);
        Assert.Equal(ClickEngineState.Stopped, engine.State);
    }

    [Fact]
    public async Task PauseAndResume_ContinueWithoutCreatingASecondEngineLoop()
    {
        var input = new CountingClickInput();
        await using var engine = new ClickEngine(input);
        var firstClick = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);
        var secondClick = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);

        engine.Clicked += count =>
        {
            if (count == 1)
            {
                engine.Pause();
                firstClick.TrySetResult();
            }
            else if (count == 2)
            {
                secondClick.TrySetResult();
            }
        };

        engine.Start(new ClickSettings(50, MouseButton.Right, false, 0, 0));
        await firstClick.Task.WaitAsync(TimeSpan.FromSeconds(5));
        await Task.Delay(150);
        Assert.Equal(1, input.Count);
        Assert.Equal(ClickEngineState.Paused, engine.State);

        engine.Resume();
        await secondClick.Task.WaitAsync(TimeSpan.FromSeconds(5));
        await engine.StopAsync();

        Assert.Equal(2, input.Count);
        Assert.Equal(ClickEngineState.Stopped, engine.State);
    }

    private sealed class CountingClickInput : IClickInput
    {
        private int _count;
        public int Count => Volatile.Read(ref _count);
        public void Click(ClickSettings settings) => Interlocked.Increment(ref _count);
        public ScreenPoint GetCursorPosition() => new(0, 0);
    }
}
