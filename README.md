MyCityGov - Πύλη Ψηφιακών Αιτημάτων & Ραντεβού με τον Δήμο

Αυτό το έργο αναπτύχθηκε στο πλαίσιο του μαθήματος "Ανάπτυξη Διαδικτυακής Υπηρεσίας σε Κατανεμημένο Περιβάλλον" (Θέμα 6). Λειτουργεί ως κόμβος σε ένα κατανεμημένο οικοσύστημα υπηρεσιών, υποστηρίζοντας την υποβολή αιτημάτων και τον προγραμματισμό ραντεβού με τις δημοτικές υπηρεσίες.

🏛️ Αρχιτεκτονική

Back-end: Spring Boot, Layered Architecture (Controller - Service - Repository) με χρήση Hexagonal Architecture (Ports/Adapters) για εξωτερικές υπηρεσίες.

Βάση Δεδομένων: H2 (embedded file database).

UI: Spring MVC & Thymeleaf (Stateful, Cookie-based Authentication).

REST API: JSON API (Stateless, JWT Authentication) για χρήση από SPA/Clients.

🔑 Χαρακτηριστικά Ασφαλείας

UI Authentication: Spring Security με sessions/cookies.

API Authentication: JSON Web Tokens (JWT) με φίλτρο AuthTokenFilter.

Ρόλοι Χρηστών: USER (Πολίτης), EMPLOYEE (Υπάλληλος), ADMIN (Διαχειριστής Δήμου).

🔗 Εξωτερικές Υπηρεσίες (Ports)

Η εφαρμογή καταναλώνει τις εξής εξωτερικές (mock) υπηρεσίες:

CitizenIdPort: Προσομοιώνει την ταυτοποίηση μέσω Gov ID (έλεγχος ΑΦΜ/ΑΜΚΑ).

NotificationPort: Προσομοιώνει την αποστολή Email/SMS για ενημέρωση.

FileStoragePort: Προσομοιώνει την αποθήκευση συνημμένων αρχείων (π.χ. σε S3/MinIO).

🚀 Εκτέλεση

Για την εκτέλεση της εφαρμογής, χρησιμοποιήστε το Maven Wrapper:

# MacOS / Linux
./mvnw spring-boot:run

# Windows
./mvnw.cmd spring-boot:run


🔗 Χρήσιμοι Σύνδεσμοι (μετά την εκκίνηση)

Εφαρμογή UI: http://localhost:8080/
