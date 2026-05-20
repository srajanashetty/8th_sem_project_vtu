package com.edutrack.config;

import org.hibernate.boot.model.naming.Identifier;
import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.hibernate.engine.jdbc.env.spi.JdbcEnvironment;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TablePrefixStrategy extends CamelCaseToUnderscoresNamingStrategy {
    @Override
    public Identifier toPhysicalTableName(Identifier name, JdbcEnvironment context) {
        Identifier underscored = super.toPhysicalTableName(name, context);
        if (underscored == null) return null;
        String prefix = "vtu_";
        // To avoid double prefixing if something is already named vtu_
        if (underscored.getText().startsWith(prefix)) {
            return underscored;
        }
        return new Identifier(prefix + underscored.getText(), underscored.isQuoted());
    }
}
