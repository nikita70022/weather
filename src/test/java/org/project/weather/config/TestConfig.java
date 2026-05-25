package org.project.weather.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.hibernate.SessionFactory;
import org.project.weather.shared.config.DataSourceConfig;
import org.project.weather.shared.config.HibernateConfig;
import org.project.weather.shared.config.SpringConfig;
import org.project.weather.shared.config.WebApplicationInitializer;
import org.springframework.context.annotation.*;
import org.springframework.orm.hibernate5.HibernateTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;


@Configuration
@Profile("test")
@ComponentScan(
        basePackages = {
                "org.project.weather"},
        excludeFilters = @ComponentScan.Filter(
                type = FilterType.ASSIGNABLE_TYPE,
                classes = {SpringConfig.class, HibernateConfig.class, DataSourceConfig.class,
                        WebApplicationInitializer.class}
        )
)
@EnableTransactionManagement
@Import({TestDataSourceConfig.class, TestHibernateConfig.class})
public class TestConfig {

    @Bean
    public HibernateTransactionManager transactionManager(SessionFactory sessionFactory) {
        return new HibernateTransactionManager(sessionFactory);
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper().findAndRegisterModules();
    }

}