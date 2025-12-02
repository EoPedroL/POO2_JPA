module org.poo2_jpa {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    requires static lombok;

    opens org.poo2_jpa to javafx.fxml;
    exports org.poo2_jpa;
    opens org.poo2_jpa.model;
}