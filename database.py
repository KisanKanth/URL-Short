import sqlite3
from datetime import datetime

def get_db():
    conn = sqlite3.connect('urls.db')
    conn.row_factory = sqlite3.Row  # access columns by name
    return conn

def init_db():
    conn = get_db()
    cur = conn.cursor()

    # URLs table
    cur.execute('''
        CREATE TABLE IF NOT EXISTS urls (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            original_url TEXT NOT NULL,
            short_code TEXT UNIQUE NOT NULL,
            custom_alias TEXT UNIQUE,
            title TEXT,
            created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            expires_at TIMESTAMP,
            is_active BOOLEAN DEFAULT 1,
            total_clicks INTEGER DEFAULT 0
        )
    ''')

    # Clicks table for analytics
    cur.execute('''
        CREATE TABLE IF NOT EXISTS clicks (
            id INTEGER PRIMARY KEY AUTOINCREMENT,
            url_id INTEGER NOT NULL,
            clicked_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
            ip_address TEXT,
            user_agent TEXT,
            referrer TEXT,
            country TEXT,
            device TEXT,
            FOREIGN KEY (url_id) REFERENCES urls(id)
        )
    ''')

    conn.commit()
    conn.close()
    print("Database initialized!")

if __name__ == '__main__':
    init_db()