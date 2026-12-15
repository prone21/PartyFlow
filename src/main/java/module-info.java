module it.uniroma2.partyflow {

    // Without this, I can't use the classes defined in these module.
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.opencsv;
    requires jbcrypt;
    requires jdk.jdi;
    requires org.apache.commons.collections4;


    // Without this, JavaFX cannot instantiate GuiApplication.
    exports it.uniroma2.partyflow.launchers to javafx.graphics;

    // Exposes the GraphicControllerCLI interface because it is used
    // in a public method signature of the exported CLIApplication class.
    exports it.uniroma2.partyflow.graphic_controllers.cli.interfaces;

    // Without this, JavaFX cannot inject widgets into fields annotated with @FXML.
    opens it.uniroma2.partyflow.graphic_controllers.gui.graphic_controllers_in_common to javafx.fxml;
    opens it.uniroma2.partyflow.graphic_controllers.gui.pp_graphic_controllers to javafx.fxml;
    opens it.uniroma2.partyflow.graphic_controllers.gui.p_graphic_controllers to javafx.fxml;

}