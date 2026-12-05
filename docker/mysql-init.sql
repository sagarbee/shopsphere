CREATE DATABASE IF NOT EXISTS shopsphere_auth;
CREATE DATABASE IF NOT EXISTS shopsphere_product;
CREATE DATABASE IF NOT EXISTS shopsphere_order;

GRANT ALL PRIVILEGES ON `shopsphere\_%`.* TO 'springuser'@'%';
FLUSH PRIVILEGES;