# L'API est démarrée et répond
GET {{base}}/health
HTTP 200
[Asserts]
header "Content-Type" contains "application/json"
jsonpath "$.status" == "UP"

# La page d'accueil isole son contexte de navigation
GET {{base}}/
HTTP 200
[Asserts]
header "Cross-Origin-Opener-Policy" == "same-origin"
