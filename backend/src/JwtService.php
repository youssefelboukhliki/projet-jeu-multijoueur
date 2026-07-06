<?php
class JwtService
{
    private string $secret;
    private int $expirationSeconds;

    public function __construct(string $secret, int $expirationSeconds = 86400)
    {
        $this->secret = $secret;
        $this->expirationSeconds = $expirationSeconds;
    }

    public function generate(array $payload): string
    {
        $header = ['typ' => 'JWT', 'alg' => 'HS256'];
        $payload['iat'] = time();
        $payload['exp'] = time() + $this->expirationSeconds;

        $base64Header = $this->base64UrlEncode(json_encode($header));
        $base64Payload = $this->base64UrlEncode(json_encode($payload));
        $signature = hash_hmac('sha256', "$base64Header.$base64Payload", $this->secret, true);

        return "$base64Header.$base64Payload." . $this->base64UrlEncode($signature);
    }

    public function verify(string $token): array
    {
        $parts = explode('.', $token);
        if (count($parts) !== 3) {
            throw new RuntimeException('Token JWT invalide');
        }

        [$base64Header, $base64Payload, $base64Signature] = $parts;
        $signature = $this->base64UrlDecode($base64Signature);
        $expected = hash_hmac('sha256', "$base64Header.$base64Payload", $this->secret, true);

        if (!hash_equals($expected, $signature)) {
            throw new RuntimeException('Signature JWT invalide');
        }

        $payload = json_decode($this->base64UrlDecode($base64Payload), true);
        if (!is_array($payload)) {
            throw new RuntimeException('Payload JWT invalide');
        }
        if (isset($payload['exp']) && time() > (int)$payload['exp']) {
            throw new RuntimeException('Session expirée');
        }

        return $payload;
    }

    private function base64UrlEncode(string $data): string
    {
        return rtrim(strtr(base64_encode($data), '+/', '-_'), '=');
    }

    private function base64UrlDecode(string $data): string
    {
        $remainder = strlen($data) % 4;
        if ($remainder) {
            $data .= str_repeat('=', 4 - $remainder);
        }
        return base64_decode(strtr($data, '-_', '+/')) ?: '';
    }
}
