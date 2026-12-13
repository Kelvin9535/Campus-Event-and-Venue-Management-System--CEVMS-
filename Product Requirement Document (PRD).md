# PRD — Campus Event and Venue Management System (CEVMS)

## 1. Overview & Constraints
- **Platform:** Java desktop application using `javax.swing` / `java.awt` only (no JavaFX, web UI, or external DBs like MySQL/SQLite).
- **Persistence:** Plain `.txt` files for all records; changes must survive app restarts and stay consistent across roles.
- **Roles (5):** Event Manager, Event Organiser, Participant, Venue Officer, Finance Officer.
- **Deliverables:** Java source + sample `.txt` files + run instructions, plus report (UML use case & class diagrams, OOP justification, screenshots of UI & `.txt` files, additional feature, limitations/conclusion, and per-member GenAI prompt logs).

## 2. Core Roles & Capabilities
- **Event Manager:** Manage organiser accounts; review, approve, or reject event proposals (with remarks); require venue confirmation before registration opens; manage event categories and capacity policies; view event status summaries and attendance trends.
- **Event Organiser:** Create, edit, and submit event proposals (details and fees); request venues and track booking status; open/close registration after approval; monitor registration lists/capacity; record attendance, publish updates, and view own event feedback.
- **Participant:** Manage profile; search events by date, category, and availability; register or withdraw within deadlines and capacity limits; view payment status, event history, and registration confirmation; submit ratings and written feedback for attended events.
- **Venue Officer:** Add, edit, and deactivate venues (capacity, location, facilities); approve or reject venue requests (with reasons); prevent overlapping venue bookings; view venue schedules and utilisation summaries.
- **Finance Officer:** Manage event fees; review, verify, or reject payments (with reasons) and update registration payment status; process withdrawal refunds per refund policy; generate event-wise payment, refund, and outstanding balance summaries.

## 3. End-to-End Workflow
1. Organiser drafts/submits an event proposal with fees and requests a venue.
2. Event Manager reviews and approves/rejects (with remarks); Venue Officer confirms a non-conflicting venue before registration opens.
3. Organiser opens registration once approved and venue-confirmed.
4. Participants register (or withdraw) within rules; Finance Officer verifies/rejects payments or processes refunds.
5. Organiser records attendance; eligible participants submit ratings/feedback; reports/summaries reflect shared `.txt` state.

## 4. Mandatory Business Rules
- **(i) No Venue Overlaps:** Overlapping time slots on the same active venue are blocked.
- **(ii) Capacity Cap:** Active registrations cannot exceed approved/venue capacity.
- **(iii) No Duplicate Registrations:** A participant cannot hold duplicate active registrations for the same event.
- **(iv) Distinct Payment vs. Registration States:** Registration status (e.g., pending, confirmed, withdrawn, waitlisted) and payment status (e.g., unpaid, pending verification, verified, rejected, refunded) must stay separate and clear.
- **(v) Closed/Rejected/Cancelled Events:** Rejected or cancelled events cannot accept new registrations.

## 5. Proposed `.txt` Data Files & Core Entities
- `users.txt` (`User` hierarchy: role, credentials/status, profile fields)
- `venues.txt` (`Venue`: id, name, location, capacity, facilities, active flag)
- `events.txt` (`Event`: id, organiserId, title, category, date/time window, fee, capacity, venueId, approvalStatus, registrationOpen)
- `bookings.txt` (`VenueBooking`: id, eventId, venueId, start/end slot, status, reason)
- `registrations.txt` (`Registration`: id, eventId, participantId, regStatus, paymentStatus, timestamp)
- `payments.txt` (`PaymentRecord`: id, registrationId, amount, type/status, reason, refundAmount)
- `feedback.txt` (`Feedback`: id, eventId, participantId, rating, comment)

## 6. Out of Scope (v1)
- Relational/NoSQL databases, web/mobile/JavaFX frontends, live payment gateways, email/SMS servers.

## 7. Build Slices (One Chat Per Slice)
- **Slice 1:** Domain models, OOP base/interfaces, exception types, and `.txt` repository layer + sample `.txt` data.
- **Slice 2:** Authentication, role router, and base Swing shell/navigation.
- **Slice 3:** Event Organiser & Event Manager proposal/approval flow.
- **Slice 4:** Venue Officer management & overlap-safe booking flow.
- **Slice 5:** Participant registration/withdrawal + Finance Officer payment/refund flow.
- **Slice 6:** Attendance, feedback, reports/summaries, and end-to-end persistence verification.