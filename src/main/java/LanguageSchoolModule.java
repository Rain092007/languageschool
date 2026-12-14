import java.sql.Connection;

import com.google.inject.AbstractModule;
import com.google.inject.Scopes;

public class LanguageSchoolModule extends AbstractModule {
    private final Connection connection;

    public LanguageSchoolModule(Connection connection) {
        this.connection = connection;
    }

    @Override
    protected void configure() {
        bind(Connection.class).toInstance(connection);
        bind(LessonPersistence.class).to(SQLiteLessonPersistence.class).in(Scopes.SINGLETON);
    }
}
