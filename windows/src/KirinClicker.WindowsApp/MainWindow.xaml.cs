using System.ComponentModel;
using System.Windows;
using KirinClicker.WindowsApp.ViewModels;
namespace KirinClicker.WindowsApp;
public partial class MainWindow : Window
{
    private readonly MainViewModel _viewModel = new();
    private FloatingPanelWindow? _floatingPanel;
    private bool _closeStarted;

    public MainWindow()
    {
        InitializeComponent();
        DataContext = _viewModel;
        _viewModel.FloatingPanelRequested += ShowFloatingPanel;
    }

    private async void Window_Loaded(object sender, RoutedEventArgs e) =>
        await _viewModel.InitializeAsync();

    private void ShowFloatingPanel()
    {
        if (_floatingPanel is { IsVisible: true })
        {
            _floatingPanel.Activate();
            return;
        }

        _floatingPanel = new FloatingPanelWindow { DataContext = _viewModel, Owner = this };
        _floatingPanel.Closed += (_, _) => _floatingPanel = null;
        _floatingPanel.Show();
    }

    private async void Window_Closing(object? sender, CancelEventArgs e)
    {
        if (_closeStarted) return;
        e.Cancel = true;
        _closeStarted = true;

        if (_floatingPanel is { IsVisible: true })
            _floatingPanel.Close();

        try
        {
            await _viewModel.DisposeAsync();
        }
        catch (Exception exception)
        {
            MessageBox.Show(
                $"KirinClicker could not save all local data: {exception.Message}",
                "Save warning",
                MessageBoxButton.OK,
                MessageBoxImage.Warning);
        }
        finally
        {
            _viewModel.FloatingPanelRequested -= ShowFloatingPanel;
            Close();
        }
    }
}
