\# Threat Model – AI Football Training Assistant



\## Assets



\- Training sessions

\- Exercise descriptions

\- Database contents

\- API credentials

\- User accounts and permissions

\- LLM prompts and responses



\## Threat Scenarios



| Threat | Potential Impact | Mitigation |

|---|---|---|

| Prompt Injection | Unauthorized tool usage | Tool restrictions, trusted instructions |

| Data Leakage | Exposure of sensitive information | Data minimization, access control |

| Hallucination | Incorrect training information | RAG, validation, source references |

| Unauthorized Writes | Incorrect database changes | Backend authorization, human approval |

| Malicious Input | Unexpected model behavior | Input validation, output validation |

| API Key Exposure | Unauthorized API usage | Secret management, environment variables |

| Excessive Logging | Exposure of personal data | Log minimization and redaction |



\## Security Principles



\- Least Privilege

\- Defense in Depth

\- Backend-enforced authorization

\- Human-in-the-loop for sensitive actions

\- Separation of trusted instructions and untrusted content



\## Initial Security Scope



The initial implementation will use read-only AI tools.



Write operations will only be introduced after explicit user approval and backend validation.

