import os

class Compiller:
    def __init__(self):
        print("compilling JAudioOut 1.0.0")
        
        try:
            os.system("mvn clean")
            os.system("mvn install")
            print("compilling DONE")
        except:
            print("Error compilling")
        finally:
            input("click enter for exit")

if (__name__=="__main__"):
    Compiller();
