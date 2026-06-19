from flask import (Flask, render_template, request, redirect,
                   url_for, flash, jsonify, abort)
from database import get_db, init_db
from utils import (generate_short_code, is_valid_url,
                   get_url_title, generate_qr_code,
                   detect_device, get_country_from_ip)
from datetime import datetime, timedelta
import os

app = Flask(__name__)
app.secret_key = 'your-secret-key-here'
BASE_URL = 'http://localhost:5000'  # change for deployment

# Initialize database on startup
with app.app_context():
    init_db()

# ─── Home Page ─────────────────────────────────────────

@app.route('/', methods=['GET', 'POST'])
def index():
    short_url = None
    qr_path = None

    if request.method == 'POST':
        original_url = request.form.get('url', '').strip()
        custom_alias = request.form.get('alias', '').strip()
        expiry_days = request.form.get('expiry', '')

        # Validate URL
        if not original_url:
            flash('Please enter a URL!', 'warning')
            return redirect(url_for('index'))

        if not original_url.startswith(('http://', 'https://')):
            original_url = 'https://' + original_url

        if not is_valid_url(original_url):
            flash('Please enter a valid URL!', 'danger')
            return redirect(url_for('index'))

        db = get_db()

        # Check if URL already shortened
        existing = db.execute(
            'SELECT * FROM urls WHERE original_url = ?',
            (original_url,)
        ).fetchone()

        if existing and not custom_alias:
            short_url = f"{BASE_URL}/{existing['short_code']}"
            flash('URL already shortened!', 'info')
            return render_template('index.html',
                                   short_url=short_url,
                                   original_url=original_url)

        # Generate or use custom short code
        if custom_alias:
            # Check if alias is taken
            taken = db.execute(
                'SELECT id FROM urls WHERE short_code = ? OR custom_alias = ?',
                (custom_alias, custom_alias)
            ).fetchone()
            if taken:
                flash('Custom alias already taken! Try another.', 'danger')
                return redirect(url_for('index'))
            short_code = custom_alias
        else:
            # Generate unique code
            while True:
                short_code = generate_short_code()
                exists = db.execute(
                    'SELECT id FROM urls WHERE short_code = ?',
                    (short_code,)
                ).fetchone()
                if not exists:
                    break

        # Handle expiry
        expires_at = None
        if expiry_days and expiry_days.isdigit():
            expires_at = datetime.now() + timedelta(days=int(expiry_days))

        # Get page title
        title = get_url_title(original_url)

        # Save to database
        db.execute('''
            INSERT INTO urls
            (original_url, short_code, custom_alias, title, expires_at)
            VALUES (?, ?, ?, ?, ?)
        ''', (original_url, short_code,
              custom_alias or None, title, expires_at))
        db.commit()

        # Generate QR code
        short_url = f"{BASE_URL}/{short_code}"
        generate_qr_code(short_url, short_code)
        qr_path = f"qrcodes/{short_code}.png"

        flash('✅ URL shortened successfully!', 'success')
        return render_template('index.html',
                               short_url=short_url,
                               qr_path=qr_path,
                               original_url=original_url,
                               short_code=short_code)

    return render_template('index.html')

# ─── Redirect Short URL ────────────────────────────────

@app.route('/<short_code>')
def redirect_url(short_code):
    db = get_db()
    url = db.execute(
        'SELECT * FROM urls WHERE short_code = ? AND is_active = 1',
        (short_code,)
    ).fetchone()

    if not url:
        abort(404)

    # Check expiry
    if url['expires_at']:
        expires = datetime.strptime(url['expires_at'], '%Y-%m-%d %H:%M:%S.%f')
        if datetime.now() > expires:
            flash('This link has expired!', 'warning')
            return render_template('expired.html')

    # Log click
    ip = request.environ.get('HTTP_X_FORWARDED_FOR', request.remote_addr)
    user_agent = request.headers.get('User-Agent', '')
    referrer = request.referrer or 'Direct'
    device = detect_device(user_agent)
    country = get_country_from_ip(ip)

    db.execute('''
        INSERT INTO clicks
        (url_id, ip_address, user_agent, referrer, country, device)
        VALUES (?, ?, ?, ?, ?, ?)
    ''', (url['id'], ip, user_agent, referrer, country, device))

    db.execute('''
        UPDATE urls SET total_clicks = total_clicks + 1
        WHERE id = ?
    ''', (url['id'],))

    db.commit()

    return redirect(url['original_url'])

# ─── Dashboard ─────────────────────────────────────────

@app.route('/dashboard')
def dashboard():
    db = get_db()
    urls = db.execute('''
        SELECT *, datetime(created_at) as created
        FROM urls
        ORDER BY created_at DESC
    ''').fetchall()

    total_urls = len(urls)
    total_clicks = sum(u['total_clicks'] for u in urls)

    return render_template('dashboard.html',
                           urls=urls,
                           total_urls=total_urls,
                           total_clicks=total_clicks,
                           base_url=BASE_URL)

# ─── Analytics ─────────────────────────────────────────

@app.route('/analytics/<short_code>')
def analytics(short_code):
    db = get_db()
    url = db.execute(
        'SELECT * FROM urls WHERE short_code = ?',
        (short_code,)
    ).fetchone()

    if not url:
        abort(404)

    # Clicks by day (last 7 days)
    clicks_by_day = db.execute('''
        SELECT DATE(clicked_at) as day, COUNT(*) as count
        FROM clicks WHERE url_id = ?
        AND clicked_at >= datetime('now', '-7 days')
        GROUP BY DATE(clicked_at)
        ORDER BY day
    ''', (url['id'],)).fetchall()

    # Clicks by device
    clicks_by_device = db.execute('''
        SELECT device, COUNT(*) as count
        FROM clicks WHERE url_id = ?
        GROUP BY device
    ''', (url['id'],)).fetchall()

    # Clicks by country
    clicks_by_country = db.execute('''
        SELECT country, COUNT(*) as count
        FROM clicks WHERE url_id = ?
        GROUP BY country
        ORDER BY count DESC LIMIT 5
    ''', (url['id'],)).fetchall()

    # Clicks by referrer
    clicks_by_referrer = db.execute('''
        SELECT referrer, COUNT(*) as count
        FROM clicks WHERE url_id = ?
        GROUP BY referrer
        ORDER BY count DESC LIMIT 5
    ''', (url['id'],)).fetchall()

    return render_template('analytics.html',
                           url=url,
                           clicks_by_day=clicks_by_day,
                           clicks_by_device=clicks_by_device,
                           clicks_by_country=clicks_by_country,
                           clicks_by_referrer=clicks_by_referrer,
                           base_url=BASE_URL)

# ─── Delete URL ────────────────────────────────────────

@app.route('/delete/<short_code>', methods=['POST'])
def delete_url(short_code):
    db = get_db()
    db.execute('DELETE FROM urls WHERE short_code = ?', (short_code,))
    db.execute('''
        DELETE FROM clicks WHERE url_id NOT IN
        (SELECT id FROM urls)
    ''')
    db.commit()

    # Remove QR code file
    qr_path = f'static/qrcodes/{short_code}.png'
    if os.path.exists(qr_path):
        os.remove(qr_path)

    flash('URL deleted!', 'info')
    return redirect(url_for('dashboard'))

# ─── API: Shorten URL ──────────────────────────────────

@app.route('/api/shorten', methods=['POST'])
def api_shorten():
    """REST API endpoint for URL shortening"""
    data = request.get_json()
    if not data or 'url' not in data:
        return jsonify({'error': 'URL required'}), 400

    original_url = data['url']
    if not is_valid_url(original_url):
        return jsonify({'error': 'Invalid URL'}), 400

    short_code = generate_short_code()
    db = get_db()
    db.execute(
        'INSERT INTO urls (original_url, short_code) VALUES (?, ?)',
        (original_url, short_code)
    )
    db.commit()

    return jsonify({
        'original_url': original_url,
        'short_url': f'{BASE_URL}/{short_code}',
        'short_code': short_code
    })

# ─── 404 Handler ───────────────────────────────────────

@app.errorhandler(404)
def page_not_found(e):
    return render_template('404.html'), 404

if __name__ == '__main__':
    app.run(debug=True)