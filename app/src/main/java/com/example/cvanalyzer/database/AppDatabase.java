package com.example.cvanalyzer.database;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;
import androidx.annotation.NonNull;
import com.example.cvanalyzer.models.AnalysisResult;
import com.example.cvanalyzer.models.CV;
import com.example.cvanalyzer.models.InterviewQuestion;
import com.example.cvanalyzer.models.Skill;
import com.example.cvanalyzer.models.User;

/**
 * AppDatabase - قاعدة البيانات الرئيسية
 * 
 * Entities:
 * - User
 * - CV
 * - Skill
 * - AnalysisResult
 * 
 * Version: 3
 */
@Database(entities = {
                User.class,
                CV.class,
                Skill.class,
                AnalysisResult.class,
                com.example.cvanalyzer.models.CVProfile.class,
                com.example.cvanalyzer.models.Job.class,
                com.example.cvanalyzer.models.JobRequirement.class,
                com.example.cvanalyzer.models.JobSkillRequirement.class,
                com.example.cvanalyzer.models.ExperienceRule.class,
                com.example.cvanalyzer.models.KeywordRequirement.class,
                InterviewQuestion.class
}, version = 8, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {
        // ...

        private static final String DATABASE_NAME = "cv_analyzer_db";
        private static volatile AppDatabase instance;
        private static final int NUMBER_OF_THREADS = 4;
        static final java.util.concurrent.ExecutorService databaseWriteExecutor = java.util.concurrent.Executors
                        .newFixedThreadPool(NUMBER_OF_THREADS);

        // DAOs
        public abstract UserDao userDao();

        public abstract CVDao cvDao();

        public abstract SkillDao skillDao();

        public abstract AnalysisResultDao analysisResultDao();

        public abstract CVProfileDao cvProfileDao();

        public abstract com.example.cvanalyzer.database.JobDao jobDao();

        public abstract InterviewQuestionDao interviewQuestionDao();

        // No-op migration to prevent destructive upgrades and preserve data.
        private static final Migration MIGRATION_1_2 = new Migration(1, 2) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                }
        };

        private static final Migration MIGRATION_2_3 = new Migration(2, 3) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL("CREATE INDEX IF NOT EXISTS index_cvs_user_id ON cvs(user_id)");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS index_analysis_results_cv_id ON analysis_results(cv_id)");
                }
        };

        private static final Migration MIGRATION_3_4 = new Migration(3, 4) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `cv_profiles` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `cv_id` INTEGER NOT NULL, `full_name` TEXT, `professional_title` TEXT, `summary` TEXT, `json_personal_info` TEXT, `json_skills` TEXT, `json_experience` TEXT, `json_education` TEXT, `json_languages` TEXT, `json_certifications` TEXT, `raw_json` TEXT, `extraction_date` INTEGER NOT NULL, FOREIGN KEY(`cv_id`) REFERENCES `cvs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_cv_profiles_cv_id` ON `cv_profiles` (`cv_id`)");
                }
        };

        private static final Migration MIGRATION_4_5 = new Migration(4, 5) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL("ALTER TABLE `cv_profiles` ADD COLUMN `raw_pdf_text` TEXT");
                }
        };

        private static final Migration MIGRATION_5_6 = new Migration(5, 6) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `jobs` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `title` TEXT)");
                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `job_requirements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `job_id` INTEGER NOT NULL, `requirement_text` TEXT, FOREIGN KEY(`job_id`) REFERENCES `jobs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_job_requirements_job_id` ON `job_requirements` (`job_id`)");
                }
        };

        private static final Migration MIGRATION_6_7 = new Migration(6, 7) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `job_skill_requirements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `job_id` INTEGER NOT NULL, `skill_name` TEXT, `weight_points` INTEGER NOT NULL, FOREIGN KEY(`job_id`) REFERENCES `jobs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_job_skill_requirements_job_id` ON `job_skill_requirements` (`job_id`)");

                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `experience_rules` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `job_id` INTEGER NOT NULL, `min_years` INTEGER NOT NULL, `points` INTEGER NOT NULL, FOREIGN KEY(`job_id`) REFERENCES `jobs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_experience_rules_job_id` ON `experience_rules` (`job_id`)");

                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `keyword_requirements` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `job_id` INTEGER NOT NULL, `keyword` TEXT, `weight_points` INTEGER NOT NULL, FOREIGN KEY(`job_id`) REFERENCES `jobs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_keyword_requirements_job_id` ON `keyword_requirements` (`job_id`)");
                }
        };

        private static final Migration MIGRATION_7_8 = new Migration(7, 8) {
                @Override
                public void migrate(SupportSQLiteDatabase database) {
                        database.execSQL(
                                        "CREATE TABLE IF NOT EXISTS `interview_questions` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `job_id` INTEGER NOT NULL, `question_text` TEXT, `answer_text` TEXT, `tip_text` TEXT, FOREIGN KEY(`job_id`) REFERENCES `jobs`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )");
                        database.execSQL(
                                        "CREATE INDEX IF NOT EXISTS `index_interview_questions_job_id` ON `interview_questions` (`job_id`)");
                }
        };

        /**
         * Get Instance
         */
        public static synchronized AppDatabase getInstance(Context context) {
                if (instance == null) {
                        instance = Room.databaseBuilder(
                                        context.getApplicationContext(),
                                        AppDatabase.class,
                                        DATABASE_NAME)
                                        .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5,
                                                        MIGRATION_5_6,
                                                        MIGRATION_6_7, MIGRATION_7_8)
                                        .addCallback(sRoomDatabaseCallback)
                                        .build();
                }
                return instance;
        }

        private static RoomDatabase.Callback sRoomDatabaseCallback = new RoomDatabase.Callback() {
                @Override
                public void onOpen(@NonNull SupportSQLiteDatabase db) {
                        super.onOpen(db);
                        databaseWriteExecutor.execute(() -> {
                                com.example.cvanalyzer.database.JobDao dao = instance.jobDao();
                                // Simple check if empty then populate.
                                // Since I cannot check LiveData synchronously here easily without observer,
                                // and keeping it simple: I will use a shared pref or just check if table is
                                // empty if allowed.
                                // Or just delete and re-insert for dev purposes?
                                // Better: "INSERT OR IGNORE" logic effectively from code.

                                // Let's populate cleanly.
                                dao.deleteAllRequirements();
                                dao.deleteAllJobs();
                                dao.deleteAllJobSkills();
                                dao.deleteAllExperienceRules();
                                dao.deleteAllKeywords();

                                populateJobs(dao);

                                // Populate interview questions
                                InterviewQuestionDao iqDao = instance.interviewQuestionDao();
                                iqDao.deleteAllInterviewQuestions();
                                populateInterviewQuestions(iqDao, dao);
                        });
                }
        };

        private static void populateJobs(com.example.cvanalyzer.database.JobDao dao) {
                // 1. Frontend Developer
                long id1 = dao.insertJob(new com.example.cvanalyzer.models.Job("Frontend Developer"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id1,
                                                "3+ years of React/Vue experience"));
                // ATS Rules: Total ~100
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id1, "React", 20));
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id1, "JavaScript", 20));
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id1, "CSS", 10));
                dao.insertExperienceRule(new com.example.cvanalyzer.models.ExperienceRule((int) id1, 3, 30));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id1, "Responsive", 5));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id1, "UI", 5));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id1, "Git", 10));

                // 2. Backend Developer
                long id2 = dao.insertJob(new com.example.cvanalyzer.models.Job("Backend Developer"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id2,
                                "3+ years of Node.js/Python/Java experience"));
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id2, "Node.js", 25));
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id2, "Java", 20)); // Alternative
                dao.insertJobSkill(new com.example.cvanalyzer.models.JobSkillRequirement((int) id2, "SQL", 15));
                dao.insertExperienceRule(new com.example.cvanalyzer.models.ExperienceRule((int) id2, 3, 25));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id2, "API", 5));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id2, "Database", 5));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id2, "Server", 5));

                // 3. Full Stack Developer
                long id3 = dao.insertJob(new com.example.cvanalyzer.models.Job("Full Stack Developer"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id3,
                                                "Experience with MERN or MEAN stack"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id3,
                                "Strong understanding of both frontend and backend"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id3,
                                                "Database design and optimization skills"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id3,
                                "Version control with Git"));

                // 4. DevOps Engineer
                long id4 = dao.insertJob(new com.example.cvanalyzer.models.Job("DevOps Engineer"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id4,
                                                "Experience with CI/CD pipelines"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id4,
                                                "Proficiency in AWS/Azure/GCP"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id4,
                                "Infrastructure as Code (Terraform/Ansible)"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id4,
                                                "Scripting skills (Bash/Python)"));

                // 5. Data Scientist
                long id5 = dao.insertJob(new com.example.cvanalyzer.models.Job("Data Scientist"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id5,
                                                "Strong Python/R programming skills"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id5,
                                "Experience with Machine Learning frameworks"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id5,
                                                "Data visualization (Matplotlib/Seaborn)"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id5,
                                                "Statistical analysis proficiency"));

                // 6. Product Manager
                long id6 = dao.insertJob(new com.example.cvanalyzer.models.Job("Product Manager"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id6,
                                "Experience in product lifecycle management"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id6,
                                "Strong analytical and problem-solving skills"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id6,
                                                "Excellent communication and leadership"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id6, "Agile/Scrum methodology"));

                // 7. UI/UX Designer
                long id7 = dao.insertJob(new com.example.cvanalyzer.models.Job("UI/UX Designer"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id7,
                                                "Proficiency in Figma/Adobe XD"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id7,
                                                "Strong portfolio of design projects"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id7,
                                "Understanding of user-centered design principles"));
                dao.insertRequirement(
                                new com.example.cvanalyzer.models.JobRequirement((int) id7,
                                                "Prototyping and wireframing skills"));

                // 8. Software Architect
                long id8 = dao.insertJob(new com.example.cvanalyzer.models.Job("Software Architect"));
                dao.insertRequirement(new com.example.cvanalyzer.models.JobRequirement((int) id8, "10+ years exp"));
                dao.insertJobSkill(
                                new com.example.cvanalyzer.models.JobSkillRequirement((int) id8, "System Design", 30));
                dao.insertExperienceRule(new com.example.cvanalyzer.models.ExperienceRule((int) id8, 10, 50));
                dao.insertKeyword(new com.example.cvanalyzer.models.KeywordRequirement((int) id8, "Scalability", 20));
        }

        private static void populateInterviewQuestions(InterviewQuestionDao iqDao,
                        com.example.cvanalyzer.database.JobDao jobDao) {
                // We need to get job IDs. Since jobs were just inserted, query them
                // synchronously.
                // Jobs are inserted with auto-generated IDs; we query all jobs to map title ->
                // id.
                java.util.List<com.example.cvanalyzer.models.Job> jobs = jobDao.getAllJobsSync();
                java.util.Map<String, Integer> jobMap = new java.util.HashMap<>();
                for (com.example.cvanalyzer.models.Job j : jobs) {
                        jobMap.put(j.getTitle(), j.getId());
                }

                // --- Frontend Developer ---
                int jId = jobMap.getOrDefault("Frontend Developer", 1);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain the difference between CSS Flexbox and Grid. When would you use each?",
                                "Flexbox is one-dimensional and ideal for laying out items in a row or column. Grid is two-dimensional and best for complex page layouts with rows and columns. I use Flexbox for navbars and simple alignments, and Grid for full page structures.",
                                "Mention a real project where you chose one over the other and explain why."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What is the Virtual DOM in React and why is it important?",
                                "The Virtual DOM is an in-memory representation of the real DOM. React compares changes in the Virtual DOM with the previous version, then only updates the parts of the actual DOM that changed. This makes rendering faster and more efficient.",
                                "Relate it to performance optimization in a project you worked on."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle state management in a large React application?",
                                "For large apps I use Redux or Context API combined with useReducer. Redux provides a predictable state container with a single source of truth, making debugging and testing easier. For smaller feature-scoped state, I prefer Context API.",
                                "Discuss trade-offs between Redux, Context API, and newer tools like Zustand."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What strategies do you use to optimize frontend performance?",
                                "I use code splitting with React.lazy, memoization with useMemo and React.memo, image optimization, lazy loading, and minimize render cycles. I also use Lighthouse to audit and improve Core Web Vitals.",
                                "Give specific metrics you improved in a past project."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe how you ensure cross-browser compatibility in your applications.",
                                "I use CSS resets, feature detection with Modernizr, progressive enhancement, and test across browsers using BrowserStack. I also use Autoprefixer for vendor prefixes and polyfills for missing APIs.",
                                "Mention a specific cross-browser bug you debugged and how you resolved it."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you implement responsive design? Describe your mobile-first approach.",
                                "I start with mobile styles as the base and use media queries to progressively enhance for larger screens. I use relative units like rem and percentages, fluid grids, and test on real devices.",
                                "Show that you understand breakpoints strategy and touch-friendly UI patterns."));

                // --- Backend Developer ---
                jId = jobMap.getOrDefault("Backend Developer", 2);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you design a RESTful API? What principles do you follow?",
                                "I follow REST conventions: use proper HTTP methods (GET, POST, PUT, DELETE), meaningful resource URIs, status codes, pagination, and versioning. I also implement HATEOAS when appropriate and document with Swagger/OpenAPI.",
                                "Mention API versioning strategies and how you handle backward compatibility."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain the difference between SQL and NoSQL databases. When would you choose each?",
                                "SQL databases are relational with structured schemas, ideal for complex queries and ACID transactions. NoSQL databases like MongoDB are schema-less, better for flexible data models and horizontal scaling. I choose based on data structure and scalability needs.",
                                "Give a real example of a project where you made this decision."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle authentication and authorization in a backend system?",
                                "I use JWT tokens for stateless authentication, OAuth2 for third-party login, and role-based access control (RBAC) for authorization. Passwords are hashed with bcrypt. I also implement refresh tokens and token expiration.",
                                "Discuss security best practices like rate limiting and CORS configuration."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you optimize database query performance?",
                                "I use indexing, query optimization with EXPLAIN, connection pooling, caching frequently accessed data with Redis, and avoid N+1 queries by using eager loading. I also denormalize data when read performance is critical.",
                                "Share a specific slow query you optimized and the improvement achieved."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe your approach to error handling and logging in a backend application.",
                                "I implement centralized error handling middleware, use structured logging with levels (INFO, WARN, ERROR), and integrate monitoring tools like ELK stack or Datadog. All errors return consistent JSON responses with appropriate status codes.",
                                "Mention how you handle unexpected exceptions vs. business logic errors."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you implement and manage database migrations in production?",
                                "I use migration tools like Flyway or Liquibase for versioned, repeatable migrations. Each migration is tested in staging first, and I always write rollback scripts. I follow blue-green deployment to minimize downtime.",
                                "Discuss how you handle data migrations that involve transforming existing data."));

                // --- Full Stack Developer ---
                jId = jobMap.getOrDefault("Full Stack Developer", 3);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you manage communication between frontend and backend in a full stack app?",
                                "I use RESTful APIs or GraphQL for data exchange. I define clear API contracts, use TypeScript interfaces for type safety, handle CORS properly, and implement error boundaries on the frontend for graceful failure handling.",
                                "Mention tools like Postman or Swagger for API testing and documentation."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe the MERN stack and how its components interact.",
                                "MERN consists of MongoDB for database, Express.js as the backend framework, React for frontend, and Node.js as the runtime. Express serves APIs that React consumes, with MongoDB storing data accessed through Mongoose ODM.",
                                "Compare MERN with MEAN and explain when you would choose one over the other."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle deployment of a full stack application?",
                                "I use Docker to containerize both frontend and backend, CI/CD pipelines with GitHub Actions, and deploy to cloud platforms. Frontend is served via CDN or Nginx, backend on cloud instances with load balancing.",
                                "Discuss environment management (dev, staging, production) and secrets handling."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you implement real-time features in a web application?",
                                "I use WebSockets via Socket.io for real-time communication, or Server-Sent Events for one-way streams. For scalable solutions, I use Redis pub/sub for message broadcasting across multiple server instances.",
                                "Give an example of a real-time feature you built and the challenges you faced."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you structure your full stack project for maintainability?",
                                "I use a monorepo with separate frontend and backend directories, shared types via a common package, consistent coding standards enforced by ESLint and Prettier, and comprehensive testing at all layers.",
                                "Discuss the trade-offs between monorepo and separate repositories."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What is your approach to testing across the full stack?",
                                "I write unit tests for individual functions, integration tests for API endpoints, and end-to-end tests with Cypress. I aim for high test coverage on critical paths and use mocks for external dependencies.",
                                "Mention specific testing frameworks and your strategy for test data management."));

                // --- DevOps Engineer ---
                jId = jobMap.getOrDefault("DevOps Engineer", 4);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain the concept of Infrastructure as Code. What tools do you use?",
                                "IaC means managing infrastructure through code files rather than manual processes. I use Terraform for cloud resource provisioning and Ansible for configuration management. This ensures reproducibility, version control, and easier disaster recovery.",
                                "Discuss how you handle state management in Terraform and module reusability."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you design a CI/CD pipeline from scratch?",
                                "I set up source control triggers, automated testing stages, artifact building, staging deployment, and production release with approval gates. I use Jenkins or GitHub Actions, Docker for consistency, and implement rollback strategies.",
                                "Mention how you handle database migrations within the CI/CD pipeline."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you monitor and troubleshoot production systems?",
                                "I implement the three pillars of observability: metrics (Prometheus/Grafana), logs (ELK stack), and traces (Jaeger). I set up alerts for key SLIs and use runbooks for incident response.",
                                "Share an example of a production incident you resolved using monitoring data."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain containerization vs virtualization. When do you use each?",
                                "Containers share the host OS kernel and are lightweight, fast to start, and portable. VMs include a full OS and provide stronger isolation. I use containers for microservices and VMs for legacy apps or when strict isolation is needed.",
                                "Discuss Docker best practices like multi-stage builds and image optimization."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you implement security in a DevOps workflow?",
                                "I follow DevSecOps principles: static code analysis in CI, container image scanning, secrets management with Vault, least-privilege IAM policies, and regular security audits. I also implement network segmentation and encryption at rest and in transit.",
                                "Mention compliance frameworks you have worked with (SOC2, HIPAA, etc)."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe your experience with Kubernetes. How do you manage deployments?",
                                "I use Kubernetes for container orchestration with deployments, services, and ingress controllers. I implement rolling updates, use Helm charts for package management, and configure HPA for auto-scaling based on metrics.",
                                "Discuss how you handle persistent storage and stateful workloads in K8s."));

                // --- Data Scientist ---
                jId = jobMap.getOrDefault("Data Scientist", 5);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain the bias-variance tradeoff in machine learning.",
                                "Bias is the error from oversimplified models (underfitting), while variance is the error from overly complex models (overfitting). The goal is to find the sweet spot that minimizes total error using techniques like cross-validation and regularization.",
                                "Use a concrete example with a specific algorithm to illustrate the concept."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle missing data in a dataset?",
                                "Depending on the pattern, I use deletion (if MCAR), imputation (mean, median, KNN, or MICE), or indicator variables. For large datasets I prefer multiple imputation. I always analyze the missing data mechanism first.",
                                "Discuss how the handling strategy differs for numerical vs categorical features."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe the steps in your typical machine learning project workflow.",
                                "Problem definition, data collection, EDA, data cleaning, feature engineering, model selection, training with cross-validation, hyperparameter tuning, evaluation with appropriate metrics, and deployment with monitoring.",
                                "Mention how you decide on evaluation metrics based on the business problem."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What is the difference between supervised, unsupervised, and reinforcement learning?",
                                "Supervised learning uses labeled data for prediction (classification, regression). Unsupervised learning finds patterns in unlabeled data (clustering, dimensionality reduction). Reinforcement learning learns through trial and error with rewards.",
                                "Give a real-world use case for each type of learning."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you prevent overfitting in your models?",
                                "I use regularization (L1, L2), dropout for neural networks, cross-validation, early stopping, data augmentation, and ensemble methods. I also ensure sufficient training data and simplify the model if needed.",
                                "Discuss how you diagnose overfitting using learning curves."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain how you would build a recommendation system.",
                                "I would consider collaborative filtering (user-user or item-item similarity), content-based filtering using item features, or hybrid approaches. For scalability, I use matrix factorization (SVD) or deep learning models like neural collaborative filtering.",
                                "Discuss cold start problem and how you would address it."));

                // --- Product Manager ---
                jId = jobMap.getOrDefault("Product Manager", 6);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you prioritize features in a product backlog?",
                                "I use frameworks like RICE (Reach, Impact, Confidence, Effort) or MoSCoW method. I combine quantitative data (analytics, surveys) with qualitative insights (user interviews) and align priorities with business goals and technical constraints.",
                                "Give an example of a difficult prioritization decision and how you resolved it."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Describe how you define and measure product success.",
                                "I define success through OKRs aligned with business objectives. Key metrics include user engagement, retention, NPS, revenue impact, and task completion rates. I set up dashboards for real-time tracking and conduct regular post-launch reviews.",
                                "Mention the difference between leading and lagging indicators."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle conflicting stakeholder requirements?",
                                "I facilitate alignment by understanding each stakeholder's underlying goals, presenting data-driven arguments, and finding common ground. I use structured frameworks and ensure transparent communication about trade-offs and timelines.",
                                "Share a specific conflict you navigated and the outcome achieved."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you conduct user research and incorporate findings into the product?",
                                "I use a mix of qualitative methods (interviews, usability tests) and quantitative methods (surveys, A/B tests, analytics). Findings are synthesized into personas and journey maps, which directly inform feature specifications and design decisions.",
                                "Discuss how you balance user needs with business viability."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain your approach to writing a product requirements document.",
                                "I structure PRDs with problem statement, user stories, acceptance criteria, wireframes, technical considerations, and success metrics. I keep it concise but thorough, collaborating with engineering and design to refine requirements.",
                                "Mention how you ensure PRDs remain living documents throughout development."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you manage a product launch?",
                                "I create a launch plan covering go-to-market strategy, internal training, documentation, phased rollout, monitoring plan, and rollback criteria. I coordinate cross-functionally with marketing, sales, support, and engineering.",
                                "Discuss how you handle unexpected issues discovered just before launch."));

                // --- UI/UX Designer ---
                jId = jobMap.getOrDefault("UI/UX Designer", 7);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Walk me through your design process from research to final delivery.",
                                "I start with user research and competitive analysis, create personas, define information architecture, sketch wireframes, build high-fidelity prototypes in Figma, conduct usability tests, iterate based on feedback, and deliver design specs with assets.",
                                "Emphasize how user feedback influenced your design decisions at each stage."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you ensure accessibility in your designs?",
                                "I follow WCAG 2.1 guidelines, ensure sufficient color contrast, use semantic HTML, design for keyboard navigation, add alt text for images, and test with screen readers. I also consider cognitive and motor accessibility.",
                                "Mention specific accessibility tools you use for testing and validation."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle design disagreements with developers or stakeholders?",
                                "I back design decisions with user research data and usability testing results. I create prototypes to demonstrate the user experience, find compromises that maintain UX quality within technical constraints, and document design rationale.",
                                "Share an example where a compromise led to an even better design solution."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What is your approach to building and maintaining a design system?",
                                "I create a component library with consistent tokens (colors, typography, spacing), reusable components with clear usage guidelines, documentation, and version control. I collaborate with developers to ensure implementation matches design specifications.",
                                "Discuss how you handle design system adoption and governance across teams."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you conduct and analyze usability testing?",
                                "I define test objectives, recruit representative users, create task-based scenarios, observe users without leading them, record sessions, analyze task completion rates and pain points, and prioritize improvements by impact.",
                                "Mention both moderated and unmoderated testing methods and when you use each."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you approach designing for different platforms (web, mobile, tablet)?",
                                "I follow platform-specific design guidelines (Material Design, HIG), adapt layouts for different screen sizes, consider touch vs mouse interactions, optimize for platform-specific patterns, and maintain consistent brand identity across platforms.",
                                "Discuss responsive vs adaptive design strategies you have used."));

                // --- Software Architect ---
                jId = jobMap.getOrDefault("Software Architect", 8);
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you approach designing a scalable system architecture?",
                                "I start with requirements analysis, identify scalability dimensions (read/write, users, data), choose appropriate patterns (microservices, event-driven), design for horizontal scaling, implement caching layers, and plan for failure scenarios.",
                                "Use a specific system you designed to illustrate your thought process."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "Explain the microservices architecture pattern and its trade-offs.",
                                "Microservices decompose applications into independently deployable services. Benefits include independent scaling, technology flexibility, and team autonomy. Trade-offs include distributed system complexity, data consistency challenges, and operational overhead.",
                                "Discuss when a monolith is actually the better choice."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you handle data consistency in distributed systems?",
                                "I use patterns like Saga for distributed transactions, event sourcing for audit trails, CQRS for read/write optimization, and eventual consistency where appropriate. I choose between strong and eventual consistency based on business requirements.",
                                "Explain the CAP theorem and how it influenced your architecture decisions."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you evaluate and choose technology stacks for new projects?",
                                "I evaluate based on project requirements, team expertise, community support, performance characteristics, scalability needs, licensing, and long-term maintenance costs. I create proof-of-concepts for critical decisions and document architectural decision records.",
                                "Discuss an ADR you wrote and how it helped the team align on a decision."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "How do you ensure security at the architecture level?",
                                "I implement defense in depth: network segmentation, zero-trust architecture, encryption in transit and at rest, API gateways for rate limiting, centralized authentication (OAuth2/OIDC), and regular threat modeling with STRIDE methodology.",
                                "Mention how you handle security requirements that conflict with performance goals."));
                iqDao.insertQuestion(new InterviewQuestion(jId,
                                "What design patterns do you most commonly use and why?",
                                "I frequently use Repository pattern for data access abstraction, Observer/Event pattern for loose coupling, Strategy pattern for algorithm flexibility, Factory pattern for object creation, and Circuit Breaker for fault tolerance in distributed calls.",
                                "Explain how SOLID principles guide your pattern selection in practice."));
        }

        /**
         * Close Database
         */
        public static void closeDatabase() {
                if (instance != null && instance.isOpen()) {
                        instance.close();
                        instance = null;
                }
        }
}
