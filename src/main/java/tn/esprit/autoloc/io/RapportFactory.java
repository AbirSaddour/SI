package tn.esprit.autoloc.io;

import org.springframework.stereotype.Component;
import java.util.Map;

@Component
public class RapportFactory {

    private final Map<String, ISimulationRapport> rapports;

    public RapportFactory(Map<String, ISimulationRapport> rapports) {
        this.rapports = rapports;
    }

    public ISimulationRapport getRapport(String type) {
        ISimulationRapport rapport = rapports.get(type);
        if (rapport == null) {
            throw new IllegalArgumentException("Type de rapport inconnu : " + type);
        }
        return rapport;
    }
}
