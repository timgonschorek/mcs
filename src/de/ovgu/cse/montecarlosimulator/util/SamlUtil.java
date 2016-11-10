package de.ovgu.cse.montecarlosimulator.util;

import java.util.List;
import java.util.stream.Collectors;

import org.eclipse.emf.ecore.EObject;

import de.ovgu.cse.vecs.saml.ISamlNode;
import de.ovgu.cse.vecs.saml.helper.SamlAstHelper;
import de.ovgu.cse.vecs.saml.saml.Component;
import de.ovgu.cse.vecs.saml.saml.Declaration;
import de.ovgu.cse.vecs.saml.saml.ProbabilisticAssignment;

/**
 * TODO: rename
 * 
 * @author phillipbergt
 *
 */
public class SamlUtil {

    /**
     * For every valid {@link ProbabilisticAssignment}
     * {@link SamlAstHelper#collectAllOfType(de.ovgu.cse.vecs.saml.ISamlNode, Class)}
     * returns an invalid one. The invalid {@link ProbabilisticAssignment} is
     * specified by a probability is set to null.
     * 
     * @TODO outsource this to {@link SamlAstHelper}
     * @return
     */
    public static List<ProbabilisticAssignment> filterAssignments(
            List<ProbabilisticAssignment> probabilisticAssignments) {
        return probabilisticAssignments.stream()
                .filter(assign -> assign.getNextStateAssignments().getNextStateAssignment().size() > 0)
                .collect(Collectors.toList());
    }

    public static List<ProbabilisticAssignment> getFilteredProbs(ISamlNode node) {
        return filterAssignments(SamlAstHelper.collectAllOfType(node, ProbabilisticAssignment.class));
    }

    public static Component getComponent(EObject object) {
        if (object instanceof Declaration) {
            return (Component) object.eContainer().eContainer();
        }
        return null;
    }

}
