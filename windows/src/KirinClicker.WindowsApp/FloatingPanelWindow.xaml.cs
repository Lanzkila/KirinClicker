using System.Windows;
using System.Windows.Input;
namespace KirinClicker.WindowsApp;
public partial class FloatingPanelWindow : Window
{
    public FloatingPanelWindow() => InitializeComponent();
    private void Header_MouseLeftButtonDown(object sender, MouseButtonEventArgs e)
    {
        if (e.ButtonState == MouseButtonState.Pressed)
            DragMove();
    }
    private void CloseButton_Click(object sender, RoutedEventArgs e) => Close();
}
