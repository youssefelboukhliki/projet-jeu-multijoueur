<?php
class Database
{
    private PDO $pdo;

    public function __construct(array $config)
    {
        $host = $config['host'] ?? '127.0.0.1';
        $port = $config['port'] ?? '3306';
        $name = $config['name'] ?? 'multiplayer_quiz';
        $charset = $config['charset'] ?? 'utf8mb4';
        $user = $config['user'] ?? 'root';
        $pass = $config['pass'] ?? '';

        $dsn = "mysql:host={$host};port={$port};dbname={$name};charset={$charset}";
        $this->pdo = new PDO($dsn, $user, $pass, [
            PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION,
            PDO::ATTR_DEFAULT_FETCH_MODE => PDO::FETCH_ASSOC,
            PDO::ATTR_EMULATE_PREPARES => false,
        ]);
    }

    public function pdo(): PDO
    {
        return $this->pdo;
    }
}
