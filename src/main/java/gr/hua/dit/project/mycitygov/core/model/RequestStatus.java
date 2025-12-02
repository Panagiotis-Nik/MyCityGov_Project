package gr.hua.dit.project.mycitygov.core.model;

/**
 * Statuses for a Citizen's Request/Application.
 * Κανόνας: Υποβλήθηκε, Σε παραλαβή, Σε επεξεργασία, Σε αναμονή επιπλέον στοιχείων, Ολοκληρωμένο, Απορρίφθηκε.
 */
public enum RequestStatus {
    SUBMITTED,          // Υποβλήθηκε
    RECEIVED,           // Σε παραλαβή
    IN_PROCESSING,      // Σε επεξεργασία
    AWAITING_DOCS,      // Σε αναμονή επιπλέον στοιχείων
    COMPLETED,          // Ολοκληρωμένο
    REJECTED            // Απορρίφθηκε
}