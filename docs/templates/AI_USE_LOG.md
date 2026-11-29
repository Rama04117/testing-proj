# AI Use Log

Complete this log only for material AI assistance that influenced assessed code, tests, test data, models, or report analysis. Minor autocomplete, formatting, and grammar corrections do not require separate entries.

| Date | Tool | Purpose and prompt summary | Files or sections affected | How the output was checked | Decision |

| Nov 2026 (setup) | Claude | Explained how to install Java, Maven, and Git, and which commands to run | None (setup only) | Each command was run and its output checked | Accepted |

| Nov 22, 2026 | Claude | Drafted the first IEventRepository interface, which used BookingRequest before that class existed | IEventRepository.java | Compile check with mvn clean test failed; corrected before any push | Rejected, then corrected |

| Nov 22, 2026 | Claude | Suggested the Booking class so saveBooking matches the spec's single-object signature | Booking.java, IEventRepository.java | Compared to spec section 6.1 and the saveBooking signature | Modified |

| Nov 22, 2026 | Claude | Suggested a Booking class so saveBooking matches the spec's single-object signature | Booking.java, IEventRepository.java | Build failed because Booking referenced BookingRequest before it existed; fixed by adding BookingRequest | Modified |

| Nov 28, 2026 | Claude | Suggested the processBooking success flow and the validity and payment-failure checks | BookingManager.java | Ran mvn clean test after each change; checked against Hajar's tests and spec sections 6.2 and 7 | Modified |

## Student responsibility

For every retained output, confirm that the team:

- checked it against the project requirements;
- executed and reviewed affected tests;
- verified expected results independently; and
- can explain and modify the submitted work.
