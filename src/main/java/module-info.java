module studytaskmanager.studytaskmanager {
    requires javafx.controls;
    requires javafx.fxml;


    opens studytaskmanager.studytaskmanager to javafx.fxml;
    exports studytaskmanager.studytaskmanager;
}