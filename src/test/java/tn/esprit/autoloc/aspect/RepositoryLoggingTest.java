package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.repository.IAgenceRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class RepositoryLoggingTest {

    private RepositoryLogging aspect;
    private Logger logger;
    private List<String> loggedMessages;
    private Handler testHandler;

    @BeforeEach
    void setUp() {
        aspect = new RepositoryLogging();
        logger = Logger.getLogger(RepositoryLogging.class.getName());
        loggedMessages = new ArrayList<>();
        testHandler = new Handler() {
            @Override
            public void publish(LogRecord logRecord) {
                loggedMessages.add(logRecord.getMessage());
            }

            @Override
            public void flush() {
                // Rien à vider
            }

            @Override
            public void close() {
                // Rien à fermer
            }
        };
        logger.addHandler(testHandler);
    }

    @AfterEach
    void tearDown() {
        logger.removeHandler(testHandler);
    }

    @Test
    void logMethodEntryEtExitEnregistrentClasseEtMethode() {
        JoinPoint joinPoint = mock(JoinPoint.class);
        Signature signature = mock(Signature.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        doReturn(String.class).when(signature).getDeclaringType();
        when(signature.getName()).thenReturn("findByNom");

        aspect.logMethodEntry(joinPoint);
        aspect.logMethodExit(joinPoint);

        assertEquals(2, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("Début - Classe:"));
        assertTrue(loggedMessages.get(0).contains("String"));
        assertTrue(loggedMessages.get(0).contains("findByNom"));
        assertTrue(loggedMessages.get(1).contains("Fin - Classe:"));
        assertTrue(loggedMessages.get(1).contains("String"));
        assertTrue(loggedMessages.get(1).contains("findByNom"));
    }

    @Test
    void pointcutIntercepteAppelSurProxyRepository() {
        IAgenceRepository target = mock(IAgenceRepository.class);
        when(target.findByNom("Tunis")).thenReturn(List.of());

        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(aspect);
        IAgenceRepository proxy = factory.getProxy();

        proxy.findByNom("Tunis");

        assertEquals(2, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("Début - Classe:"));
        assertTrue(loggedMessages.get(0).contains("findByNom"));
        assertTrue(loggedMessages.get(1).contains("Fin - Classe:"));
        assertTrue(loggedMessages.get(1).contains("findByNom"));
    }
}
