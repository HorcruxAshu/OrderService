# Order Service — Spring Boot | JWT | Caching | Event Simulation | Optimized Queries

This service would be containerized using Docker and pushed to Amazon ECR. 
It would then be deployed either on Amazon ECS (Fargate) for serverless compute or Amazon EKS for Kubernetes-based orchestration. 
An Application Load Balancer (ALB) would distribute incoming traffic across running tasks/pods. 
Scaling would be enabled via Auto Scaling—ECS Service Auto Scaling for Fargate or the Horizontal Pod Autoscaler (HPA) for EKS—based on CPU, memory, or request count. 
IAM roles would secure access to ECR, Secrets Manager, and CloudWatch. 
Logs and metrics would be streamed to CloudWatch Logs and CloudWatch Metrics, enabling alerting and dashboards. 
Secrets such as the DB password and JWT secret would be stored in AWS Secrets Manager or SSM Parameter Store for secure configuration management.