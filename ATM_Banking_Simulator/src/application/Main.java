package application;


import application.controller.DashboardController;
import application.controller.LoginController;
import application.model.Account;
import application.service.AtmService;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {
    private Stage stage;
    private final AtmService service = new AtmService();

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        stage.setTitle("Campus Bank ATM Simulator");
        showLogin();
        stage.show();
    }

    public void showLogin() {
        LoginController loginController = new LoginController(this, service);
        stage.setScene(new Scene(loginController.getView(), 460, 460));
    }

    public void showDashboard(Account account) {
        DashboardController dashboardController = new DashboardController(this, service, account);
        stage.setScene(new Scene(dashboardController.getView(), 840, 620));
    }

    public static void main(String[] args) {
        launch(args);
    }
}


        
