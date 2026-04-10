# Architectural Decisions - AEM Weather Component Refactor

## 1. Security & Configuration Strategy (Tenant-Aware)
**Decision:** Replaced hardcoded API keys and global OSGi configurations with Sling Context-Aware Configuration (CAConfig).
**Reasoning:** CAConfig is the enterprise standard for multi-tenant architectures in AEM as a Cloud Service. It securely isolates configurations in the `/conf` repository tree, preventing API keys from being exposed in the source code and allowing different tenants (e.g., US vs Europe) to use different endpoints or keys.

## 2. Performance & Resilience
**Decision:** Extracted network logic from the Sling Model into a dedicated OSGi Service (`WeatherServiceImpl`) and implemented an in-memory Cache (`ConcurrentHashMap`). Added strict connection and read timeouts.
**Reasoning:** Synchronous HTTP calls in Sling Models block thread execution and severely degrade page rendering performance. By caching responses, we drastically reduce external API load and eliminate synchronous wait times for concurrent users. The timeouts ensure AEM threads are not exhausted if the third-party API becomes unresponsive.

## 3. Frontend Separation of Concerns
**Decision:** Removed inline JavaScript (`fetch`) and business logic from Sightly (HTL).
**Reasoning:** Client-side fetching exposed the API Key to the browser, causing a severe security risk. The frontend now purely consumes the server-side generated payload via `${model.weatherJson}`, mitigating XSS risks and protecting infrastructure secrets.

## 4. Dispatcher Hardening
**Decision:** Changed `filters.any` to a "Deny by Default" strategy.
**Reasoning:** The legacy wildcard allow-all (`/allow *`) was too permissive. Filters have been locked down to only allow essential traffic: `GET` requests to `/content/assessment/*` and `/etc.clientlibs/*`, protecting internal paths like `/bin`, `/conf`, and default JSON endpoints.