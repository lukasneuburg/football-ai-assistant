\# Lesson 01 – LLM Fundamentals



\## Learning Objectives



\- Understand how Large Language Models work.

\- Understand the difference between LLMs and traditional databases.

\- Understand tokens and context windows.

\- Understand how LLMs can be integrated into existing software systems.



\## Practical Application: AI Football Training Assistant



\### 1. Training Plan Generation



An LLM can interpret natural language requirements and generate structured training plans.



The generated content is a proposal and must be validated before persistence.



\### 2. LLM vs. Database



The LLM is responsible for interpreting requests and generating content.



The relational database remains the source of truth for existing exercises, training sessions and user data.



\### 3. Retrieval of Existing Exercises



The application must retrieve existing exercises from the database instead of relying exclusively on generated knowledge.



This will later be implemented using tool calling and RAG.



\### 4. Separation of Responsibilities



\*\*LLM:\*\*

\- Interpret natural language.

\- Generate training proposals.

\- Summarize retrieved information.



\*\*Backend:\*\*

\- Retrieve and validate data.

\- Enforce business rules.

\- Handle persistence and transactions.

\- Enforce authorization.



\### 5. Key Concepts



\- Tokens

\- Context Window

\- Transformer Architecture

\- Next-token prediction

\- LLM inference



\## Architecture Principle



The LLM generates proposals. The backend validates and executes business operations.



\## Next Steps



\- Compare different LLM providers.

\- Understand system prompts and prompt engineering.

\- Integrate Spring AI into the existing application.

