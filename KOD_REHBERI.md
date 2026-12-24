# Kod rehberi

| Dosya | Ne ise yarar |
|---|---|
| AbyssDefender.java | Programin giris noktasi. Pencereyi acar ve ekranlar (menu, hangar, oyun, duello) arasinda gecis yapar. |
| MenuPanel.java | Ana menu ekrani: mod secimi, ayarlar ve logo. |
| HangarPanel.java | Dalistan once denizalti secme ekrani. |
| ChapterPanel.java | Hikaye modunda bolum secme ekrani. |
| Chapter.java | Bir hikaye bolumunun verileri. |
| GamePanel.java | Tek ve iki kisilik ana oyun: oyun dongusu, carpismalar, dalgalar ve ekrana cizim. |
| DuelPanel.java | 1v1 duello modu: sarjor, mermi paketi, raundlar ve duelloya ozel carpismalar. |
| Player.java | Oyuncunun denizaltisi: konum, can, yetenek sureleri ve guclendirmeler. |
| ShipType.java | Secilebilen denizalti turleri ve ozellikleri (can, hiz, hasar, ates araligi). |
| Alien.java | Dusman yaratik. |
| Boss.java | Bolum sonu dev dusmanlari, hareketleri ve saldirilari. |
| Bullet.java | Mermi: konumu, hizi, hasari ve cizimi. |
| Asteroid.java | Kaya engeli: boyutuna gore cani vardir, mermiyi durdurur. |
| Mine.java | Deniz mayini: vurulunca cevresine hasar verir. |
| PowerUp.java | Toplanabilen guclendirme kutusu. |
| Upgrade.java | Seviye atlayinca secilen kalici gelistirme kartlari. |
| Explosion.java | Patlama parcacik efekti. |
| Popup.java | Ekranda yukari suzulen kisa yazi (hasar miktari gibi). |
| Ocean.java | Hareketli deniz arka plani. |
| Sprites.java | Piksel cizimlerini resme donusturur. |
| PixelButton.java | Oyuna ozel piksel tarzi dugme. |
| Gamepad.java | Linux'ta oyun kolunu okuyup klavye tuslarina cevirir. |
| ButtonCursor.java | Dugmeler arasinda yon tuslari ve oyun koluyla gezinme. |
| Sound.java | Ses efektlerini ve muzigi calar (karistirici). |
| Synth.java | Ses efektlerini kodla uretir (ses dosyasi kullanilmaz). |
| Music.java | Arka plan muziklerini kodla uretir ve onbellege kaydeder. |
| HighScore.java | En yuksek skorlari dosyaya kaydeder ve okur. |
| Progress.java | Acilan bolumleri dosyaya kaydeder. |

## Oyun nasil calisir

Bir zamanlayici (Timer) surekli `actionPerformed` cagirir. `runSteps` oyunu saniyede 60 adim ilerletir: `update` hesaplari yapar, `paintComponent` sonucu cizer. Tus basislari `keyPressed` ve `keyReleased` ile alinir.
