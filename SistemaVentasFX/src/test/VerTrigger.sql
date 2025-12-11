-- Ver todos los triggers del usuario
SELECT trigger_name, table_name, triggering_event, status 
FROM user_triggers 
ORDER BY table_name, trigger_name;

-- Buscar triggers que mencionen sale_items o products
SELECT trigger_name, table_name, triggering_event, status 
FROM user_triggers 
WHERE UPPER(trigger_body) LIKE '%SALE_ITEMS%' 
   OR UPPER(trigger_body) LIKE '%PRODUCTS%'
   OR UPPER(trigger_body) LIKE '%STOCK%';

-- Revisar si hay synonyms para otras tablas
SELECT synonym_name, table_name 
FROM user_synonyms 
WHERE table_name LIKE '%SALE%' OR table_name LIKE '%PRODUCT%';
