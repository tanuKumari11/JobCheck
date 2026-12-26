# Live kaise karein (₹0 mein)

Order yaad rakho: **GitHub → TiDB → Render → Vercel → Render mein Vercel ka link**

Koi site card maange toh mat daalo. Passwords sirf un sites ke "Environment Variables" mein daalna, GitHub par kabhi nahi.

## 0. Pehle laptop par chalao

Java 21, Maven aur Node 22 chahiye.

```
cd backend
mvn test
mvn spring-boot:run
```

Doosri terminal mein:

```
cd frontend
npm install
```

`.env.example` ko copy karke naam `.env` rakho, phir:

```
npm run dev
```

http://localhost:5173 kholo. upar "Live" dikhna chahiye.

## 1. GitHub

1. github.com par naya **public** repo banao: `jobcheck` (README add mat karna)
2. Is folder mein:

```
git init
git add .
git commit -m "Add JobCheck"
git branch -M main
git remote add origin https://github.com/tanuKumari11/jobcheck.git
git push -u origin main
```

3. Repo ke **Actions** tab mein green tick ka wait karo. Red ho toh error kholkar copy karo.

## 2. Database: TiDB Cloud

1. **Starter** cluster banao, free wala
2. **Connect** dabao, password generate karo aur save karo
3. Host aur username note karo

## 3. Backend: Render

**Aasan tareeka:** **New → Blueprint** chuno aur apna repo do. `render.yaml` se saari settings aur `JWT_SECRET` apne aap ban jayenge. Bas database ki values, `MODERATOR_PASSWORD` aur `FRONTEND_URL` daalna hai (Vercel link na bana ho toh abhi `http://localhost:5173` daalo). Ya phir haath se:

1. **New → Web Service**, apna repo chuno
2. Root Directory: `backend`, Language: **Docker**, Instance: **Free**
3. Health Check Path: `/api/health`
4. Environment Variables:

| Naam | Value |
|---|---|
| `DB_URL` | `jdbc:mysql://HOST:4000/jobcheck?sslMode=VERIFY_IDENTITY&createDatabaseIfNotExist=true` |
| `DB_USER` | TiDB ka username |
| `DB_PASSWORD` | TiDB ka password |
| `JWT_SECRET` | 40+ random characters |
| `MODERATOR_PASSWORD` | tumhara apna strong password |

`JWT_SECRET` banane ke liye: `node -e "console.log(require('crypto').randomBytes(32).toString('hex'))"`

5. Deploy ke baad `https://TUMHARA-LINK.onrender.com/api/health` kholo. `{"status":"UP"}` dikhna chahiye.

## 4. Frontend: Vercel

1. **Add New → Project**, wahi repo
2. Root Directory: `frontend`
3. Environment Variables:

| Naam | Value |
|---|---|
| `VITE_API_URL` | Render ka link |
| `VITE_GITHUB_URL` | repo ka link |

4. **Deploy**. Yeh link recruiter ko dena hai.

## 5. Dono ko jodo

Render mein ek aur variable: `FRONTEND_URL` = Vercel ka link. Save karne par backend dobara deploy hoga.

## 6. Check

- [ ] Phone ke incognito mein link khola
- [ ] "Check this message" dabaya, page laal hua
- [ ] Naya account banaya, ek check save kiya, ek message report kiya
- [ ] `moderator` username aur apne `MODERATOR_PASSWORD` se login karke report approve ki
- [ ] README mein live link aur video link daala

## Problem aaye toh

| Kya dikha | Kya karna |
|---|---|
| "Server is starting" khatam nahi hota | `FRONTEND_URL` check karo, phir Render ke Logs |
| Render mein `Access denied` | `DB_USER` / `DB_PASSWORD` dobara copy karo |
| `JWT_SECRET must have at least 32 characters` | Lamba secret daalo |
