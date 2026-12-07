using System.Collections.ObjectModel;
using System.ComponentModel;
using System.Runtime.CompilerServices;
using System.Windows;
using System.Windows.Threading;
using KirinClicker.WindowsApp.Automation;
using KirinClicker.WindowsApp.Commands;
using KirinClicker.WindowsApp.Game;
using KirinClicker.WindowsApp.Storage;

namespace KirinClicker.WindowsApp.ViewModels;

public sealed class MainViewModel : INotifyPropertyChanged, IAsyncDisposable
{
    private readonly IClickInput _mouseInput;
    private readonly ClickEngine _engine;
    private readonly LocalSettingsStore _settingsStore = new();
    private readonly Dispatcher _dispatcher;

    private int _intervalMs = 500;
    private MouseButton _selectedMouseButton = MouseButton.Left;
    private bool _useFixedPosition;
    private int _x;
    private int _y;
    private long _clickCount;
    private string _statusMessage = "Ready. Choose your click settings, then press Start.";
    private bool _isRunning;
    private bool _isPaused;
    private bool _isReady;
    private ClickerGameState _gameState = ClickerGameState.CreateNew();

    public MainViewModel()
    {
        _mouseInput = new Win32MouseInput();
        _engine = new ClickEngine(_mouseInput);
        _dispatcher = Application.Current?.Dispatcher ?? Dispatcher.CurrentDispatcher;

        _engine.Clicked += OnEngineClicked;
        _engine.Failed += OnEngineFailed;
        _engine.StateChanged += OnEngineStateChanged;

        MouseButtons = new ObservableCollection<MouseButton>(Enum.GetValues<MouseButton>());
        StartCommand = new RelayCommand(Start, () => IsReady && !IsRunning);
        PauseCommand = new RelayCommand(_engine.Pause, () => IsRunning && !IsPaused);
        ResumeCommand = new RelayCommand(_engine.Resume, () => IsRunning && IsPaused);
        StopCommand = new RelayCommand(Stop, () => IsRunning);
        CapturePositionCommand = new RelayCommand(CapturePosition, () => IsReady);
        ShowFloatingPanelCommand = new RelayCommand(() => FloatingPanelRequested?.Invoke(), () => IsReady);
        TapGameCommand = new RelayCommand(TapGame, () => IsReady);
        UpgradeGameCommand = new RelayCommand(UpgradeGame, () => IsReady);
        ResetGameCommand = new RelayCommand(ResetGame, () => IsReady);
    }

    public event PropertyChangedEventHandler? PropertyChanged;
    public event Action? FloatingPanelRequested;

    public ObservableCollection<MouseButton> MouseButtons { get; }
    public RelayCommand StartCommand { get; }
    public RelayCommand PauseCommand { get; }
    public RelayCommand ResumeCommand { get; }
    public RelayCommand StopCommand { get; }
    public RelayCommand CapturePositionCommand { get; }
    public RelayCommand ShowFloatingPanelCommand { get; }
    public RelayCommand TapGameCommand { get; }
    public RelayCommand UpgradeGameCommand { get; }
    public RelayCommand ResetGameCommand { get; }

    public int IntervalMs
    {
        get => _intervalMs;
        set
        {
            if (SetProperty(ref _intervalMs, value))
                NotifyCommands();
        }
    }

    public MouseButton SelectedMouseButton
    {
        get => _selectedMouseButton;
        set => SetProperty(ref _selectedMouseButton, value);
    }

    public bool UseFixedPosition
    {
        get => _useFixedPosition;
        set => SetProperty(ref _useFixedPosition, value);
    }

    public int X
    {
        get => _x;
        set => SetProperty(ref _x, value);
    }

    public int Y
    {
        get => _y;
        set => SetProperty(ref _y, value);
    }

    public long ClickCount
    {
        get => _clickCount;
        private set
        {
            if (SetProperty(ref _clickCount, value))
                OnPropertyChanged(nameof(ClickCountLabel));
        }
    }

    public string StatusMessage
    {
        get => _statusMessage;
        private set => SetProperty(ref _statusMessage, value);
    }

    public bool IsRunning
    {
        get => _isRunning;
        private set
        {
            if (SetProperty(ref _isRunning, value))
            {
                OnPropertyChanged(nameof(EngineStateText));
                NotifyCommands();
            }
        }
    }

    public bool IsPaused
    {
        get => _isPaused;
        private set
        {
            if (SetProperty(ref _isPaused, value))
            {
                OnPropertyChanged(nameof(EngineStateText));
                NotifyCommands();
            }
        }
    }

    public bool IsReady
    {
        get => _isReady;
        private set
        {
            if (SetProperty(ref _isReady, value))
                NotifyCommands();
        }
    }

    public string EngineStateText => !IsRunning ? "STOPPED" : IsPaused ? "PAUSED" : "RUNNING";
    public string ClickCountLabel => $"{ClickCount:N0} clicks";
    public long Coins => _gameState.Coins;
    public string CoinsLabel => $"{Coins:N0}";
    public int TapPower => _gameState.TapPower;
    public string TapPowerLabel => $"x{TapPower}";
    public long UpgradeCost => _gameState.UpgradeCost;
    public string UpgradeCostLabel => $"Upgrade cost: {UpgradeCost:N0} coins";
    public long Level => (_gameState.Coins / 100) + 1;
    public string LevelLabel => $"LEVEL {Level:N0}";
    public int GameProgress => (int)(_gameState.Coins % 100);
    public string GameProgressLabel => $"{GameProgress}% to next level";

    public async Task InitializeAsync(CancellationToken cancellationToken = default)
    {
        try
        {
            var preferences = await _settingsStore.LoadAsync(cancellationToken);
            IntervalMs = Math.Clamp(preferences.IntervalMs, ClickSettings.MinimumIntervalMs, ClickSettings.MaximumIntervalMs);

            if (Enum.TryParse<MouseButton>(preferences.MouseButton, true, out var button))
                SelectedMouseButton = button;

            UseFixedPosition = preferences.UseFixedPosition;
            X = preferences.X;
            Y = preferences.Y;
            _gameState = ClickerGameState.Restore(preferences.Coins, preferences.TapPower);
            RefreshGameProperties();
            IsReady = true;
            StatusMessage = _settingsStore.RecoveredCorruptFilePath is { } backupPath
                ? $"Settings data was invalid. The original file was preserved at: {backupPath}"
                : "Settings loaded from your local Windows profile.";
        }
        catch (OperationCanceledException) when (cancellationToken.IsCancellationRequested)
        {
            throw;
        }
        catch (Exception exception)
        {
            IsReady = true;
            StatusMessage = $"Settings could not be loaded. Defaults are active: {exception.Message}";
        }
    }

    public async Task SaveAsync(CancellationToken cancellationToken = default)
    {
        var preferences = new AppPreferences
        {
            IntervalMs = Math.Clamp(IntervalMs, ClickSettings.MinimumIntervalMs, ClickSettings.MaximumIntervalMs),
            MouseButton = SelectedMouseButton.ToString(),
            UseFixedPosition = UseFixedPosition,
            X = X,
            Y = Y,
            Coins = Coins,
            TapPower = TapPower
        };
        await _settingsStore.SaveAsync(preferences, cancellationToken);
    }

    private void Start()
    {
        try
        {
            var settings = new ClickSettings(IntervalMs, SelectedMouseButton, UseFixedPosition, X, Y);
            settings.Validate();
            ClickCount = 0;
            _engine.Start(settings);
            StatusMessage = UseFixedPosition
                ? $"Clicking at screen position ({X}, {Y})."
                : "Clicking at the current mouse position.";
        }
        catch (Exception exception)
        {
            StatusMessage = $"Could not start Auto Clicker: {exception.Message}";
        }
    }

    private void Stop()
    {
        _ = _engine.StopAsync();
        StatusMessage = "Stopping Auto Clicker...";
    }

    private void CapturePosition()
    {
        try
        {
            var point = _mouseInput.GetCursorPosition();
            X = point.X;
            Y = point.Y;
            UseFixedPosition = true;
            StatusMessage = $"Captured screen position ({X}, {Y}).";
        }
        catch (Exception exception)
        {
            StatusMessage = $"Could not capture the cursor position: {exception.Message}";
        }
    }

    private void TapGame()
    {
        if (!_gameState.TryTap(out var next))
        {
            StatusMessage = "The coin limit has been reached. No further coins can be added.";
            return;
        }
        _gameState = next;
        RefreshGameProperties();
        _ = SaveGameSafelyAsync();
    }

    private void UpgradeGame()
    {
        if (!_gameState.TryUpgrade(out var next))
        {
            StatusMessage = Coins < UpgradeCost
                ? $"Not enough coins. Upgrade cost: {UpgradeCost:N0}."
                : "Tap power is already at its supported maximum.";
            return;
        }
        _gameState = next;
        RefreshGameProperties();
        StatusMessage = $"Tap power upgraded to {TapPower}.";
        _ = SaveGameSafelyAsync();
    }

    private void ResetGame()
    {
        var result = MessageBox.Show(
            "Reset all Clicker Game coins and tap power?",
            "Reset Clicker Game",
            MessageBoxButton.YesNo,
            MessageBoxImage.Warning,
            MessageBoxResult.No);

        if (result != MessageBoxResult.Yes)
            return;

        _gameState = ClickerGameState.CreateNew();
        RefreshGameProperties();
        StatusMessage = "Clicker Game progress reset.";
        _ = SaveGameSafelyAsync();
    }

    private async Task SaveGameSafelyAsync()
    {
        try
        {
            await SaveAsync();
        }
        catch (Exception exception)
        {
            await _dispatcher.InvokeAsync(() => StatusMessage = $"Game data could not be saved: {exception.Message}");
        }
    }

    private void RefreshGameProperties()
    {
        OnPropertyChanged(nameof(Coins));
        OnPropertyChanged(nameof(CoinsLabel));
        OnPropertyChanged(nameof(TapPower));
        OnPropertyChanged(nameof(TapPowerLabel));
        OnPropertyChanged(nameof(UpgradeCost));
        OnPropertyChanged(nameof(UpgradeCostLabel));
        OnPropertyChanged(nameof(Level));
        OnPropertyChanged(nameof(LevelLabel));
        OnPropertyChanged(nameof(GameProgress));
        OnPropertyChanged(nameof(GameProgressLabel));
    }

    private void OnEngineClicked(long count) =>
        _dispatcher.InvokeAsync(() => ClickCount = count);

    private void OnEngineFailed(string message) =>
        _dispatcher.InvokeAsync(() => StatusMessage = $"Auto Clicker stopped: {message}");

    private void OnEngineStateChanged(ClickEngineState state)
    {
        _dispatcher.InvokeAsync(() =>
        {
            IsRunning = state != ClickEngineState.Stopped;
            IsPaused = state == ClickEngineState.Paused;
            if (state == ClickEngineState.Stopped && StatusMessage.StartsWith("Stopping", StringComparison.Ordinal))
                StatusMessage = "Auto Clicker stopped.";
        });
    }

    private void NotifyCommands()
    {
        StartCommand.NotifyCanExecuteChanged();
        PauseCommand.NotifyCanExecuteChanged();
        ResumeCommand.NotifyCanExecuteChanged();
        StopCommand.NotifyCanExecuteChanged();
        CapturePositionCommand.NotifyCanExecuteChanged();
        ShowFloatingPanelCommand.NotifyCanExecuteChanged();
        TapGameCommand.NotifyCanExecuteChanged();
        UpgradeGameCommand.NotifyCanExecuteChanged();
        ResetGameCommand.NotifyCanExecuteChanged();
    }

    private bool SetProperty<T>(ref T field, T value, [CallerMemberName] string? propertyName = null)
    {
        if (EqualityComparer<T>.Default.Equals(field, value))
            return false;
        field = value;
        OnPropertyChanged(propertyName);
        return true;
    }

    private void OnPropertyChanged([CallerMemberName] string? propertyName = null) =>
        PropertyChanged?.Invoke(this, new PropertyChangedEventArgs(propertyName));

    public async ValueTask DisposeAsync()
    {
        _engine.Clicked -= OnEngineClicked;
        _engine.Failed -= OnEngineFailed;
        _engine.StateChanged -= OnEngineStateChanged;
        await _engine.DisposeAsync();
        await SaveAsync();
    }
}
