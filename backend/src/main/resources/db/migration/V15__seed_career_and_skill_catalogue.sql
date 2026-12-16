
-- ============================================================
-- V15: Seed Career and Skill Catalogue
-- ============================================================

-- 1. SKILLS
INSERT INTO skills (name, slug, category, description)
VALUES
('Java', 'java', 'TECHNICAL', 'Java programming language and object-oriented development.'),
('Python', 'python', 'TECHNICAL', 'Python programming for software development and data applications.'),
('JavaScript', 'javascript', 'TECHNICAL', 'JavaScript programming for web development.'),
('TypeScript', 'typescript', 'TECHNICAL', 'Strongly typed JavaScript development.'),
('HTML', 'html', 'TECHNICAL', 'Semantic HTML and web document structure.'),
('CSS', 'css', 'TECHNICAL', 'Web styling, layouts and responsive design.'),
('React', 'react', 'TECHNICAL', 'Component-based frontend development using React.'),
('Spring Boot', 'spring-boot', 'TECHNICAL', 'Java backend development using Spring Boot.'),
('SQL', 'sql', 'TECHNICAL', 'Relational database querying and manipulation.'),
('PostgreSQL', 'postgresql', 'TOOL', 'Relational database management using PostgreSQL.'),
('REST API Development', 'rest-api-development', 'TECHNICAL', 'Design and implementation of RESTful APIs.'),
('Git', 'git', 'TOOL', 'Version control and collaborative development.'),
('Docker', 'docker', 'TOOL', 'Containerization and application deployment.'),
('Linux', 'linux', 'TOOL', 'Linux operating system and command-line administration.'),
('Data Structures and Algorithms', 'data-structures-algorithms', 'TECHNICAL', 'Core data structures, algorithms and complexity analysis.'),
('Object-Oriented Programming', 'object-oriented-programming', 'TECHNICAL', 'Object-oriented design principles and programming.'),
('Machine Learning', 'machine-learning', 'TECHNICAL', 'Machine learning algorithms and predictive modelling.'),
('Scikit-learn', 'scikit-learn', 'TOOL', 'Machine learning implementation using Scikit-learn.'),
('Data Analysis', 'data-analysis', 'TECHNICAL', 'Data cleaning, exploration and analytical interpretation.'),
('Statistics', 'statistics', 'DOMAIN', 'Statistical analysis and probability concepts.'),
('Data Visualization', 'data-visualization', 'TECHNICAL', 'Visual representation of data and analytical findings.'),
('Pandas', 'pandas', 'TOOL', 'Data manipulation and analysis using Pandas.'),
('NumPy', 'numpy', 'TOOL', 'Numerical computing using NumPy.'),
('FastAPI', 'fastapi', 'TOOL', 'Python API development using FastAPI.'),
('Cloud Computing', 'cloud-computing', 'DOMAIN', 'Cloud infrastructure and computing concepts.'),
('CI/CD', 'ci-cd', 'TECHNICAL', 'Continuous integration and continuous delivery pipelines.'),
('Networking', 'networking', 'DOMAIN', 'Computer networking fundamentals and protocols.'),
('Cybersecurity Fundamentals', 'cybersecurity-fundamentals', 'DOMAIN', 'Security principles, threats and defensive practices.'),
('UI/UX Design', 'ui-ux-design', 'DOMAIN', 'User interface and user experience design.'),
('Wireframing and Prototyping', 'wireframing-prototyping', 'TECHNICAL', 'Interface wireframing and interactive prototyping.'),
('Software Testing', 'software-testing', 'TECHNICAL', 'Software quality assurance and testing practices.'),
('Agile Methodologies', 'agile-methodologies', 'DOMAIN', 'Agile software development and project workflows.'),
('System Design', 'system-design', 'TECHNICAL', 'Design of scalable and maintainable software systems.'),
('Communication', 'communication', 'SOFT', 'Clear written and verbal professional communication.'),
('Problem Solving', 'problem-solving', 'SOFT', 'Analytical reasoning and structured problem solving.'),
('Teamwork', 'teamwork', 'SOFT', 'Collaboration within multidisciplinary teams.'),
('Product Management', 'product-management', 'DOMAIN', 'Product strategy, prioritization and lifecycle management.'),
('Requirements Analysis', 'requirements-analysis', 'DOMAIN', 'Gathering and analysing business and user requirements.'),
('Figma', 'figma', 'TOOL', 'Interface design and prototyping using Figma.')
ON CONFLICT (slug) DO UPDATE SET
    name = EXCLUDED.name,
    category = EXCLUDED.category,
    description = EXCLUDED.description,
    is_active = TRUE,
    updated_at = CURRENT_TIMESTAMP;


-- 2. CAREER ROLES
INSERT INTO career_roles (name, slug, category, description)
VALUES
('Software Developer', 'software-developer', 'Software Development',
 'Develops, tests and maintains software applications.'),
('Frontend Developer', 'frontend-developer', 'Software Development',
 'Builds responsive and interactive user interfaces.'),
('Backend Developer', 'backend-developer', 'Software Development',
 'Develops server-side applications, APIs and database integrations.'),
('Full Stack Developer', 'full-stack-developer', 'Software Development',
 'Develops both frontend and backend application components.'),
('Data Analyst', 'data-analyst', 'Data and Analytics',
 'Analyses datasets to identify trends and support business decisions.'),
('Data Scientist', 'data-scientist', 'Data and Analytics',
 'Uses statistics and machine learning to extract insights from data.'),
('Machine Learning Engineer', 'machine-learning-engineer', 'Artificial Intelligence',
 'Builds, evaluates and deploys machine learning systems.'),
('AI Engineer', 'ai-engineer', 'Artificial Intelligence',
 'Develops and integrates AI-powered applications and services.'),
('DevOps Engineer', 'devops-engineer', 'Cloud and Infrastructure',
 'Automates software delivery and manages deployment infrastructure.'),
('Cloud Engineer', 'cloud-engineer', 'Cloud and Infrastructure',
 'Designs and maintains cloud-based infrastructure and services.'),
('Cybersecurity Analyst', 'cybersecurity-analyst', 'Cybersecurity',
 'Monitors systems and identifies and mitigates security threats.'),
('UI/UX Designer', 'ui-ux-designer', 'Design',
 'Designs usable and accessible digital product experiences.'),
('Product Manager', 'product-manager', 'Product and Management',
 'Defines product strategy and coordinates product development.'),
('QA Engineer', 'qa-engineer', 'Software Quality',
 'Ensures software quality through systematic testing.'),
('Data Engineer', 'data-engineer', 'Data and Analytics',
 'Builds and maintains data pipelines and data infrastructure.')
ON CONFLICT (slug) DO UPDATE SET
    name = EXCLUDED.name,
    category = EXCLUDED.category,
    description = EXCLUDED.description,
    is_active = TRUE,
    updated_at = CURRENT_TIMESTAMP;


-- 3. CAREER-SKILL MAPPINGS
-- Weight represents the relative importance of a skill
-- for a particular career, on a scale from 0.001 to 1.000.

INSERT INTO career_skills
    (career_role_id, skill_id, importance, weight, rationale)
SELECT
    cr.career_role_id,
    s.skill_id,
    m.importance,
    m.weight,
    m.rationale
FROM (
    VALUES

    -- SOFTWARE DEVELOPER
    ('software-developer', 'java', 'REQUIRED', 0.900, 'Common language for enterprise software development.'),
    ('software-developer', 'data-structures-algorithms', 'REQUIRED', 1.000, 'Essential for efficient problem solving.'),
    ('software-developer', 'object-oriented-programming', 'REQUIRED', 0.900, 'Core software design and programming concepts.'),
    ('software-developer', 'git', 'IMPORTANT', 0.750, 'Required for version control and collaboration.'),
    ('software-developer', 'sql', 'IMPORTANT', 0.700, 'Useful for application data management.'),
    ('software-developer', 'problem-solving', 'REQUIRED', 0.900, 'Fundamental engineering competency.'),

    -- FRONTEND DEVELOPER
    ('frontend-developer', 'html', 'REQUIRED', 1.000, 'Foundation of web page structure.'),
    ('frontend-developer', 'css', 'REQUIRED', 1.000, 'Essential for visual presentation and layouts.'),
    ('frontend-developer', 'javascript', 'REQUIRED', 1.000, 'Primary language for browser interactions.'),
    ('frontend-developer', 'react', 'IMPORTANT', 0.900, 'Widely used component-based frontend framework.'),
    ('frontend-developer', 'typescript', 'IMPORTANT', 0.750, 'Improves maintainability and type safety.'),
    ('frontend-developer', 'git', 'IMPORTANT', 0.650, 'Supports collaborative development.'),

    -- BACKEND DEVELOPER
    ('backend-developer', 'java', 'REQUIRED', 0.950, 'Common backend programming language.'),
    ('backend-developer', 'spring-boot', 'REQUIRED', 0.950, 'Backend application development framework.'),
    ('backend-developer', 'sql', 'REQUIRED', 0.900, 'Essential for relational database operations.'),
    ('backend-developer', 'postgresql', 'IMPORTANT', 0.800, 'Relational database implementation.'),
    ('backend-developer', 'rest-api-development', 'REQUIRED', 1.000, 'Essential for backend service communication.'),
    ('backend-developer', 'git', 'IMPORTANT', 0.650, 'Version control and team collaboration.'),
    ('backend-developer', 'docker', 'OPTIONAL', 0.450, 'Useful for consistent deployment environments.'),

    -- FULL STACK DEVELOPER
    ('full-stack-developer', 'html', 'REQUIRED', 0.800, 'Frontend page structure.'),
    ('full-stack-developer', 'css', 'REQUIRED', 0.800, 'Frontend presentation and responsive layouts.'),
    ('full-stack-developer', 'javascript', 'REQUIRED', 1.000, 'Core frontend programming language.'),
    ('full-stack-developer', 'react', 'IMPORTANT', 0.850, 'Frontend application development.'),
    ('full-stack-developer', 'java', 'IMPORTANT', 0.800, 'Backend programming capability.'),
    ('full-stack-developer', 'spring-boot', 'IMPORTANT', 0.800, 'Backend framework knowledge.'),
    ('full-stack-developer', 'sql', 'REQUIRED', 0.850, 'Database querying and manipulation.'),
    ('full-stack-developer', 'rest-api-development', 'REQUIRED', 0.900, 'Connects frontend and backend services.'),

    -- DATA ANALYST
    ('data-analyst', 'sql', 'REQUIRED', 1.000, 'Essential for querying structured datasets.'),
    ('data-analyst', 'python', 'IMPORTANT', 0.800, 'Supports data processing and analysis.'),
    ('data-analyst', 'pandas', 'IMPORTANT', 0.850, 'Data manipulation and cleaning.'),
    ('data-analyst', 'statistics', 'REQUIRED', 0.900, 'Supports accurate analytical interpretation.'),
    ('data-analyst', 'data-analysis', 'REQUIRED', 1.000, 'Core responsibility of the role.'),
    ('data-analyst', 'data-visualization', 'REQUIRED', 0.900, 'Communicates findings effectively.'),
    ('data-analyst', 'communication', 'IMPORTANT', 0.700, 'Explains insights to stakeholders.'),

    -- DATA SCIENTIST
    ('data-scientist', 'python', 'REQUIRED', 1.000, 'Primary language for scientific computing.'),
    ('data-scientist', 'statistics', 'REQUIRED', 1.000, 'Foundation of statistical modelling.'),
    ('data-scientist', 'machine-learning', 'REQUIRED', 0.950, 'Enables predictive modelling.'),
    ('data-scientist', 'scikit-learn', 'IMPORTANT', 0.850, 'Machine learning model implementation.'),
    ('data-scientist', 'pandas', 'IMPORTANT', 0.850, 'Data preparation and analysis.'),
    ('data-scientist', 'numpy', 'IMPORTANT', 0.800, 'Numerical and scientific computing.'),
    ('data-scientist', 'sql', 'IMPORTANT', 0.750, 'Retrieving and manipulating datasets.'),
    ('data-scientist', 'data-visualization', 'IMPORTANT', 0.750, 'Communicating model results and insights.'),

    -- MACHINE LEARNING ENGINEER
    ('machine-learning-engineer', 'python', 'REQUIRED', 1.000, 'Primary language for ML engineering.'),
    ('machine-learning-engineer', 'machine-learning', 'REQUIRED', 1.000, 'Core competency for building ML systems.'),
    ('machine-learning-engineer', 'scikit-learn', 'REQUIRED', 0.900, 'Model training and evaluation.'),
    ('machine-learning-engineer', 'numpy', 'IMPORTANT', 0.800, 'Numerical computation.'),
    ('machine-learning-engineer', 'pandas', 'IMPORTANT', 0.800, 'Dataset preparation.'),
    ('machine-learning-engineer', 'fastapi', 'IMPORTANT', 0.750, 'Exposes models through APIs.'),
    ('machine-learning-engineer', 'docker', 'IMPORTANT', 0.750, 'Supports reproducible model deployment.'),
    ('machine-learning-engineer', 'git', 'IMPORTANT', 0.650, 'Tracks code and model development.'),

    -- AI ENGINEER
    ('ai-engineer', 'python', 'REQUIRED', 0.950, 'Common language for AI application development.'),
    ('ai-engineer', 'machine-learning', 'REQUIRED', 0.900, 'Fundamental AI and ML concepts.'),
    ('ai-engineer', 'rest-api-development', 'REQUIRED', 0.850, 'Integrates external AI services.'),
    ('ai-engineer', 'fastapi', 'IMPORTANT', 0.800, 'Builds Python-based AI service endpoints.'),
    ('ai-engineer', 'sql', 'IMPORTANT', 0.650, 'Manages application and AI-related data.'),
    ('ai-engineer', 'docker', 'IMPORTANT', 0.700, 'Supports application deployment.'),
    ('ai-engineer', 'problem-solving', 'REQUIRED', 0.850, 'Handles complex AI integration challenges.'),

    -- DEVOPS ENGINEER
    ('devops-engineer', 'linux', 'REQUIRED', 1.000, 'Core operating environment for infrastructure.'),
    ('devops-engineer', 'docker', 'REQUIRED', 0.950, 'Application containerization.'),
    ('devops-engineer', 'git', 'REQUIRED', 0.850, 'Source control and collaboration.'),
    ('devops-engineer', 'ci-cd', 'REQUIRED', 1.000, 'Automates build and deployment workflows.'),
    ('devops-engineer', 'cloud-computing', 'IMPORTANT', 0.900, 'Cloud infrastructure management.'),
    ('devops-engineer', 'networking', 'IMPORTANT', 0.750, 'Infrastructure connectivity and troubleshooting.'),

    -- CLOUD ENGINEER
    ('cloud-engineer', 'cloud-computing', 'REQUIRED', 1.000, 'Core cloud infrastructure competency.'),
    ('cloud-engineer', 'linux', 'REQUIRED', 0.850, 'Server administration and operations.'),
    ('cloud-engineer', 'networking', 'REQUIRED', 0.900, 'Cloud network configuration.'),
    ('cloud-engineer', 'docker', 'IMPORTANT', 0.800, 'Containerized application deployment.'),
    ('cloud-engineer', 'ci-cd', 'IMPORTANT', 0.750, 'Automated infrastructure and application delivery.'),
    ('cloud-engineer', 'git', 'IMPORTANT', 0.650, 'Infrastructure and configuration versioning.'),

    -- CYBERSECURITY ANALYST
    ('cybersecurity-analyst', 'cybersecurity-fundamentals', 'REQUIRED', 1.000, 'Core security concepts and threat awareness.'),
    ('cybersecurity-analyst', 'networking', 'REQUIRED', 0.900, 'Understanding network communication and threats.'),
    ('cybersecurity-analyst', 'linux', 'IMPORTANT', 0.800, 'Security analysis in Linux environments.'),
    ('cybersecurity-analyst', 'python', 'IMPORTANT', 0.650, 'Supports automation and security scripting.'),
    ('cybersecurity-analyst', 'problem-solving', 'REQUIRED', 0.850, 'Investigates and resolves security incidents.'),

    -- UI/UX DESIGNER
    ('ui-ux-designer', 'ui-ux-design', 'REQUIRED', 1.000, 'Primary design competency.'),
    ('ui-ux-designer', 'wireframing-prototyping', 'REQUIRED', 0.950, 'Creates and validates interface concepts.'),
    ('ui-ux-designer', 'figma', 'IMPORTANT', 0.900, 'Common interface design and prototyping tool.'),
    ('ui-ux-designer', 'communication', 'IMPORTANT', 0.800, 'Communicates design decisions.'),
    ('ui-ux-designer', 'teamwork', 'IMPORTANT', 0.750, 'Collaborates with product and engineering teams.'),

    -- PRODUCT MANAGER
    ('product-manager', 'product-management', 'REQUIRED', 1.000, 'Core product strategy and management competency.'),
    ('product-manager', 'requirements-analysis', 'REQUIRED', 0.950, 'Translates user and business needs into requirements.'),
    ('product-manager', 'communication', 'REQUIRED', 1.000, 'Aligns stakeholders and communicates product direction.'),
    ('product-manager', 'agile-methodologies', 'IMPORTANT', 0.850, 'Coordinates iterative product delivery.'),
    ('product-manager', 'data-analysis', 'IMPORTANT', 0.700, 'Uses evidence to support product decisions.'),
    ('product-manager', 'teamwork', 'REQUIRED', 0.850, 'Coordinates cross-functional teams.'),

    -- QA ENGINEER
    ('qa-engineer', 'software-testing', 'REQUIRED', 1.000, 'Core quality assurance competency.'),
    ('qa-engineer', 'java', 'IMPORTANT', 0.650, 'Useful for automated testing in Java environments.'),
    ('qa-engineer', 'python', 'IMPORTANT', 0.650, 'Supports test automation.'),
    ('qa-engineer', 'sql', 'IMPORTANT', 0.700, 'Validates application database operations.'),
    ('qa-engineer', 'git', 'IMPORTANT', 0.650, 'Version control for test code.'),
    ('qa-engineer', 'problem-solving', 'REQUIRED', 0.850, 'Identifies, isolates and reports defects.'),

    -- DATA ENGINEER
    ('data-engineer', 'python', 'REQUIRED', 0.900, 'Supports data pipeline development.'),
    ('data-engineer', 'sql', 'REQUIRED', 1.000, 'Essential for data transformation and querying.'),
    ('data-engineer', 'postgresql', 'IMPORTANT', 0.800, 'Relational data storage and management.'),
    ('data-engineer', 'pandas', 'IMPORTANT', 0.700, 'Useful for data manipulation.'),
    ('data-engineer', 'docker', 'IMPORTANT', 0.700, 'Supports reproducible data services.'),
    ('data-engineer', 'cloud-computing', 'IMPORTANT', 0.850, 'Cloud-based data infrastructure.'),
    ('data-engineer', 'linux', 'IMPORTANT', 0.700, 'Supports pipeline execution and administration.')

) AS m(role_slug, skill_slug, importance, weight, rationale)
JOIN career_roles cr ON cr.slug = m.role_slug
JOIN skills s ON s.slug = m.skill_slug
ON CONFLICT (career_role_id, skill_id) DO UPDATE SET
    importance = EXCLUDED.importance,
    weight = EXCLUDED.weight,
    rationale = EXCLUDED.rationale;
