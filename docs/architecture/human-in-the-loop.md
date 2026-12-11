\# Human-in-the-loop Architecture



\## Goal



Ensure that AI-generated training plans are reviewed before they are persisted.



\## Workflow



1\. User submits a training request.

2\. AI generates a structured training proposal.

3\. Backend validates the proposal.

4\. Frontend displays the proposal for review.

5\. User approves or modifies the proposal.

6\. Backend persists the approved training plan.



\## Responsibilities



\### LLM

\- Interpret requests

\- Generate proposals

\- Suggest existing exercises



\### Backend

\- Validate input and output

\- Enforce business rules

\- Check authorization

\- Handle persistence and transactions



\### User

\- Review generated content

\- Approve or reject proposals

\- Remain responsible for the final training plan



\## Design Principle



AI-generated proposals must never be persisted as official training sessions without explicit user approval.

