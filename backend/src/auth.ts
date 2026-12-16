import jwt from 'jsonwebtoken';
import type {Request,Response,NextFunction} from 'express';
export type AuthUser={id:string,email:string,role:string};
const secret=()=>{const s=process.env.JWT_SECRET||'';if(s.length<32) throw new Error('JWT_SECRET must be at least 32 characters');return s;};
export function signToken(user:AuthUser){return jwt.sign(user,secret(),{expiresIn:'12h',issuer:'medo-vpn'});}
declare global {namespace Express {interface Request {user?:AuthUser}}}
export function requireAuth(req:Request,res:Response,next:NextFunction){try{const h=req.headers.authorization||'';const token=h.startsWith('Bearer ')?h.slice(7):'';req.user=jwt.verify(token,secret(),{issuer:'medo-vpn'}) as AuthUser;next();}catch{return res.status(401).json({error:'Authentication required'});}}
export function requireAdmin(req:Request,res:Response,next:NextFunction){if(req.user?.role!=='admin')return res.status(403).json({error:'Admin access required'});next();}
