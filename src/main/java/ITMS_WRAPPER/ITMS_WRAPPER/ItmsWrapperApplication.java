package ITMS_WRAPPER.ITMS_WRAPPER;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;

/*
@SpringBootApplication(exclude = {
	    DataSourceAutoConfiguration.class,
	    HibernateJpaAutoConfiguration.class
	}) */

@SpringBootApplication
public class ItmsWrapperApplication 
{

    public static void main(String[] args) {
        SpringApplication.run(ItmsWrapperApplication.class, args);
    }
}