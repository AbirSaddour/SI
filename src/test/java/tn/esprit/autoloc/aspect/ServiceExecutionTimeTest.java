package tn.esprit.autoloc.aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import tn.esprit.autoloc.service.IAgenceService;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Handler;
import java.util.logging.LogRecord;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ServiceExecutionTimeTest {

    private ServiceExecutionTime aspect;
    private Logger logger;
    private List<String> loggedMessages;
    private Handler testHandler;

    @BeforeEach
    void setUp() {
        aspect = new ServiceExecutionTime();
        logger = Logger.getLogger(ServiceExecutionTime.class.getName());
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
    void logExecutionTimeRetourneResultatEtLogueDuree() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        when(joinPoint.getTarget()).thenReturn("cible");
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("findAll");
        when(joinPoint.proceed()).thenReturn("resultat");

        Object result = aspect.logExecutionTime(joinPoint);

        assertEquals("resultat", result);
        assertEquals(2, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("Début de l'exécution"));
        assertTrue(loggedMessages.get(0).contains("findAll"));
        assertTrue(loggedMessages.get(1).contains("Fin de l'exécution"));
        assertTrue(loggedMessages.get(1).contains("Temps d'exécution:"));
        assertTrue(loggedMessages.get(1).contains("ms"));
    }

    @Test
    void pointcutIntercepteAppelSurProxyService() {
        IAgenceService target = mock(IAgenceService.class);
        when(target.findAll()).thenReturn(List.of());

        AspectJProxyFactory factory = new AspectJProxyFactory(target);
        factory.addAspect(aspect);
        IAgenceService proxy = factory.getProxy();

        proxy.findAll();

        assertEquals(2, loggedMessages.size());
        assertTrue(loggedMessages.get(0).contains("Début de l'exécution"));
        assertTrue(loggedMessages.get(0).contains("findAll"));
        assertTrue(loggedMessages.get(1).contains("Fin de l'exécution"));
        assertTrue(loggedMessages.get(1).contains("Temps d'exécution:"));
        assertTrue(loggedMessages.get(1).contains("ms"));
    }
}
