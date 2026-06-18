import random
import string
import qrcode
import os
import re
from urllib.parse import urlparse
import requests

def generate_short_code(length=6):
    """Generate random short code like 'aB3xYz'"""
    characters = string.ascii_letters + string.digits
    return ''.join(random.choices(characters, k=length))

def is_valid_url(url):
    """Check if URL is valid"""
    try:
        result = urlparse(url)
        return all([result.scheme in ['http', 'https'], result.netloc])
    except Exception:
        return False

def get_url_title(url):
    """Fetch page title from URL"""
    try:
        response = requests.get(url, timeout=5)
        match = re.search(r'<title>(.*?)</title>',
                          response.text, re.IGNORECASE)
        if match:
            return match.group(1).strip()[:100]
    except Exception:
        pass
    return urlparse(url).netloc  # fallback to domain name

def generate_qr_code(url, short_code):
    """Generate QR code image for the short URL"""
    qr = qrcode.QRCode(
        version=1,
        error_correction=qrcode.constants.ERROR_CORRECT_L,
        box_size=10,
        border=4
    )
    qr.add_data(url)
    qr.make(fit=True)

    img = qr.make_image(fill_color="black", back_color="white")

    qr_dir = 'static/qrcodes'
    os.makedirs(qr_dir, exist_ok=True)

    path = f'{qr_dir}/{short_code}.png'
    img.save(path)
    return path

def detect_device(user_agent):
    """Detect device type from user agent"""
    ua = user_agent.lower()
    if 'mobile' in ua or 'android' in ua or 'iphone' in ua:
        return 'Mobile'
    elif 'tablet' in ua or 'ipad' in ua:
        return 'Tablet'
    return 'Desktop'

def get_country_from_ip(ip):
    """Get country from IP address using free API"""
    try:
        if ip in ['127.0.0.1', 'localhost']:
            return 'Local'
        response = requests.get(
            f'http://ip-api.com/json/{ip}', timeout=3
        )
        data = response.json()
        return data.get('country', 'Unknown')
    except Exception:
        return 'Unknown'