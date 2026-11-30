# Contributing to FinSight AI

Thanks for contributing to **FinSight AI**!

## Development Workflow
1. Fork the repository and create a feature branch (`git checkout -b feat/your-feature`).
2. Ensure all 4 modules compile cleanly (`./mvnw clean package -DskipTests`)[span_3](start_span)[span_3](end_span).
3. Never commit `.env` files, real API keys, or sample bank statement PDFs containing real PII.
4. Open a Pull Request describing your changes and which microservice (`api-gateway`, `user-auth-service`, `finance-ai-service`, or `eureka-server`) is affected[span_4](start_span)[span_4](end_span).
