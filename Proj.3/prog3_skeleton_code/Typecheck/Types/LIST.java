
package Typecheck.Types;
import java.util.ArrayList;
public class LIST extends Type {
   public ArrayList<Type> typelist;

   public LIST(ArrayList<Type> tl) {
      this.typelist = tl;
   }

   public boolean canAccept(Type tt) {
      for (Type t: tt.getSynonyms()) {
         if (t instanceof ARRAY) {
            ARRAY arr = (ARRAY) t;
            return this.typelist.stream()
               .allMatch(e -> e.canAccept(arr.type));
         } else if (t instanceof LIST) {
            LIST list = (LIST) t;

            if ((list.typelist).size() != this.typelist.size()) {
               continue;
            }
            boolean ret = true;
            for (int i = 0; i < typelist.size(); i++) {
               Type thisType = this.typelist.get(i);
               Type thatType = list.typelist.get(i);
               if (thisType == null || thatType == null) {
                  ret = false;
                  break;
               }
               ret &= thisType.canAccept(thatType);
            }
            if (ret == true) {return true;}
         }
      }
      return false;
   }

   public String toString() {
      String ret = "";
      ret += ("LIST(\n");
      for (Type t: this.typelist) {
         ret += ("\t" + (t == null ? "null" : t.toString()) + "\n");
      }
      ret += (")");
      return ret;
   }
}
