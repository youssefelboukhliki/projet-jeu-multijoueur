<?php
function input_json(): array
{
    $raw = file_get_contents('php://input') ?: '';
    if (trim($raw) === '') {
        return [];
    }
    $data = json_decode($raw, true);
    if (!is_array($data)) {
        Response::error('JSON invalide', 400);
    }
    return $data;
}

function required_fields(array $data, array $fields): void
{
    foreach ($fields as $field) {
        if (!array_key_exists($field, $data) || trim((string)$data[$field]) === '') {
            Response::error("Champ obligatoire manquant : $field", 422);
        }
    }
}

function get_authorization_header(): ?string
{
    $header = $_SERVER['HTTP_AUTHORIZATION'] ?? $_SERVER['REDIRECT_HTTP_AUTHORIZATION'] ?? null;
    if (!$header && function_exists('apache_request_headers')) {
        $headers = apache_request_headers();
        $header = $headers['Authorization'] ?? $headers['authorization'] ?? null;
    }
    return $header;
}

function auth_user(JwtService $jwt): array
{
    $header = get_authorization_header();
    if (!$header || !preg_match('/Bearer\s+(.*)$/i', $header, $matches)) {
        Response::error('Authentification requise', 401);
    }

    try {
        return $jwt->verify(trim($matches[1]));
    } catch (Throwable $e) {
        Response::error($e->getMessage(), 401);
    }
}
