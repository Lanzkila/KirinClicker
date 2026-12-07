namespace KirinClicker.WindowsApp.Automation;
public enum ClickEngineState { Stopped, Running, Paused }
public sealed class ClickEngine : IAsyncDisposable
{
    private readonly IClickInput _input;
    private readonly object _sync = new();
    private CancellationTokenSource? _cancellation;
    private Task? _worker;
    private TaskCompletionSource _resumeSignal = CompletedSignal();
    private bool _isPaused;
    private long _clickCount;

    public ClickEngine(IClickInput input) => _input = input ?? throw new ArgumentNullException(nameof(input));
    public event Action<long>? Clicked;
    public event Action<string>? Failed;
    public event Action<ClickEngineState>? StateChanged;

    public ClickEngineState State
    {
        get
        {
            lock (_sync)
            {
                if (_cancellation is null) return ClickEngineState.Stopped;
                return _isPaused ? ClickEngineState.Paused : ClickEngineState.Running;
            }
        }
    }

    public void Start(ClickSettings settings)
    {
        ArgumentNullException.ThrowIfNull(settings);
        settings.Validate();
        var startSignal = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);

        lock (_sync)
        {
            if (_worker is { IsCompleted: false })
                throw new InvalidOperationException("The click engine is already active.");
            _cancellation?.Dispose();
            _cancellation = new CancellationTokenSource();
            _resumeSignal = CompletedSignal();
            _isPaused = false;
            Interlocked.Exchange(ref _clickCount, 0);
            var token = _cancellation.Token;
            _worker = Task.Run(async () =>
            {
                await startSignal.Task.ConfigureAwait(false);
                await RunAsync(settings, token).ConfigureAwait(false);
            }, CancellationToken.None);
        }

        StateChanged?.Invoke(ClickEngineState.Running);
        startSignal.TrySetResult();
    }

    public void Pause()
    {
        lock (_sync)
        {
            if (_cancellation is null || _worker is not { IsCompleted: false } || _isPaused) return;
            _isPaused = true;
            _resumeSignal = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);
        }
        StateChanged?.Invoke(ClickEngineState.Paused);
    }

    public void Resume()
    {
        lock (_sync)
        {
            if (_cancellation is null || !_isPaused) return;
            _isPaused = false;
            _resumeSignal.TrySetResult();
        }
        StateChanged?.Invoke(ClickEngineState.Running);
    }

    public async Task StopAsync()
    {
        Task? worker;
        lock (_sync)
        {
            if (_cancellation is null) return;
            _cancellation.Cancel();
            _resumeSignal.TrySetResult();
            worker = _worker;
        }
        if (worker is not null)
        {
            try { await worker.ConfigureAwait(false); }
            catch (OperationCanceledException) { }
        }
    }

    private async Task RunAsync(ClickSettings settings, CancellationToken cancellationToken)
    {
        try
        {
            while (!cancellationToken.IsCancellationRequested)
            {
                Task resumeTask;
                lock (_sync)
                    resumeTask = _isPaused ? _resumeSignal.Task : Task.CompletedTask;

                await resumeTask.WaitAsync(cancellationToken).ConfigureAwait(false);
                cancellationToken.ThrowIfCancellationRequested();
                _input.Click(settings);
                var count = Interlocked.Increment(ref _clickCount);
                Clicked?.Invoke(count);
                await Task.Delay(settings.IntervalMs, cancellationToken).ConfigureAwait(false);
            }
        }
        catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
        {
            // Normal Stop behavior.
        }
        catch (Exception exception)
        {
            Failed?.Invoke(exception.Message);
        }
        finally
        {
            lock (_sync)
            {
                _cancellation?.Dispose();
                _cancellation = null;
                _worker = null;
                _isPaused = false;
                _resumeSignal.TrySetResult();
            }
            StateChanged?.Invoke(ClickEngineState.Stopped);
        }
    }

    private static TaskCompletionSource CompletedSignal()
    {
        var signal = new TaskCompletionSource(TaskCreationOptions.RunContinuationsAsynchronously);
        signal.SetResult();
        return signal;
    }

    public ValueTask DisposeAsync() => new(StopAsync());
}
