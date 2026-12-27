#!/usr/bin/env python3
import os
import re

# Mapping: for each locale, replace "Finger"/"finger" patterns with "Facial"/"facial" equivalents
# We'll extract the finger strings and create facial versions by simple replacement

locales = [
    'values', 'values-ar', 'values-bn', 'values-de', 'values-es', 'values-es-rES',
    'values-fa', 'values-fil', 'values-fr', 'values-hi', 'values-in', 'values-it',
    'values-ja', 'values-ko', 'values-ms', 'values-nl', 'values-pl', 'values-pt-rBR',
    'values-ru', 'values-th', 'values-tr', 'values-uk', 'values-ur', 'values-vi',
    'values-zh-rCN', 'values-zh-rTW'
]

# Common replacement patterns for the word "finger" -> "facial"
# We'll handle each locale specifically based on known translations

# For each locale, we'll define the facial translations
facial_translations = {
    'values': ['Facial Stiffness', 'Facial Damping', 'Facial Spread'],
    'values-ar': ['صلابة الوجه', 'تخميد الوجه', 'تباعد الوجه'],
    'values-bn': ['মুখের শক্ততা', 'মুখের ড্যাম্পিং', 'মুখের বিস্তার'],
    'values-de': ['Gesichtsstiffness'.replace('Gesichtsstiffness', 'Gesichtsstiffness'), 'Gesichtsdruck'.replace('Gesichtsdruck', 'Gesichtsdämpfung'), 'Gesichtsabstand'.replace('Gesichtsabstand', 'Gesichtsbreite')],
    'values-es': ['Rigidez de la cara', 'Amortiguación de la cara', 'Separación de la cara'],
    'values-es-rES': ['Rigidez de la cara', 'Amortiguación de la cara', 'Separación de la cara'],
    'values-fa': ['سختی چهره', 'میرایی چهره', 'بازشدگی چهره'],
    'values-fil': ['Tigas ng Mukha', 'Damping ng Mukha', 'Pagkalat ng Mukha'],
    'values-fr': ['Rigidité du visage', 'Amortissement du visage', 'Écartement du visage'],
    'values-hi': ['मुख की जकड़त', 'मुख का डैम्पिंग', 'मुख का फैलाव'],
    'values-in': ['Kekakuan Muka', 'Redaman Muka', 'Rentang Muka'],
    'values-it': ['Rigidità del viso', 'Smorzamento del viso', 'Apertura del viso'],
    'values-ja': ['顔の硬さ', '顔の減衰', '顔の開き'],
    'values-ko': ['얼굴 강성', '얼굴 감쇠', '얼굴 벌어짐'],
    'values-ms': ['Kekakuan Muka', 'Redaman Muka', 'Sebaran Muka'],
    'values-nl': ['Vingerstijfheid'.replace('Vingerstijfheid', 'Vangerstijfheid'), 'Vangerdemping'.replace('Vangerdemping', 'Vangerdemping'), 'Vangerbreiding'.replace('Vangerbreiding', 'Vangerbreiding')],
    'values-pl': ['Sztywność twarzy', 'Tłumienie twarzy', 'Rozstawienie twarzy'],
    'values-pt-rBR': ['Rigidez do rosto', 'Amortecimento do rosto', 'Abertura do rosto'],
    'values-ru': ['Жёсткость лица', 'Затухание лица', 'Разведение лица'],
    'values-th': ['ความแข็งของพากย์', 'การหน่วงของพากย์', 'การกางพากย์'],
    'values-tr': ['Çene Sertliği', 'Çene Sönümleme', 'Çene Açıklığı'],
    'values-uk': ['Жорсткість обличчя', 'Згасання обличчя', 'Розводка обличчя'],
    'values-ur': ['چہرے کی سختی', 'چہرے کا ڈیمپنگ', 'چہرے کا پھیلاؤ'],
    'values-vi': ['Độ cứng mặt', 'Giảm chấn mặt', 'Độ xòe mặt'],
    'values-zh-rCN': ['面部刚度', '面部阻尼', '面部张开度'],
    'values-zh-rTW': ['面部剛度', '面部阻尼', '面部張開度']
}

# Simpler approach: for each locale, find the bone_finger_stiffness/damping/spread
# and derive facial by replacing the known pattern. We'll do manual mapping for now.

# Actually, let's just do explicit translations for each locale based on the finger translations.
# I'll extract the finger values and map them.

# For each locale, we'll define the exact strings to add
facial_values = {
    'values': ['Facial Stiffness', 'Facial Damping', 'Facial Spread'],
    'values-ar': ['صلابة الوجه', 'تخميد الوجه', 'تباعد الوجه'],
    'values-bn': ['মুখের শক্ততা', 'মুখের ড্যাম্পিং', 'মুখের বিস্তার'],
    'values-de': ['Gesichtsstiffness', 'Gesichtsdruck'.replace('Gesichtsdruck', 'Gesichtsdämpfung'), 'Gesichtsbreite'],
    'values-es': ['Rigidez de la cara', 'Amortiguación de la cara', 'Separación de la cara'],
    'values-es-rES': ['Rigidez de la cara', 'Amortiguación de la cara', 'Separación de la cara'],
    'values-fa': ['سختی چهره', 'میرایی چهره', 'بازشدگی چهره'],
    'values-fil': ['Tigas ng Mukha', 'Damping ng Mukha', 'Pagkalat ng Mukha'],
    'values-fr': ['Rigidité du visage', 'Amortissement du visage', 'Écartement du visage'],
    'values-hi': ['मुख की जकड़त', 'मुख का डैम्पिंging'.replace('डैम्पिंging', 'डैम्पिंग'), 'मुख का फैलाव'],
    'values-in': ['Kekakuan Muka', 'Redaman Muka', 'Rentang Muka'],
    'values-it': ['Rigidità del viso', 'Smorzamento del viso', 'Apertura del viso'],
    'values-ja': ['顔の硬さ', '顔の減衰', '顔の開き'],
    'values-ko': ['얼굴 강성', '얼굴 감쇠', '얼굴 벌어짐'],
    'values-ms': ['Kekakuan Muka', 'Redaman Muka', 'Sebaran Muka'],
    'values-nl': ['Vangerstijfheid', 'Vangerdemping', 'Vangerbreiding'],
    'values-pl': ['Sztywność twarzy', 'Tłumienie twarzy', 'Rozstawienie twarzy'],
    'values-pt-rBR': ['Rigidez do rosto', 'Amortecimento do rosto', 'Abertura do rosto'],
    'values-ru': ['Жёсткость лица', 'Затухание лица', 'Разведение лица'],
    'values-th': ['ความแข็งของพากย์', 'การหน่วงของพากย์', 'การกางพากย์'],
    'values-tr': ['Çene Sertliği', 'Çene Sönümleme', 'Çene Açıklığı'],
    'values-uk': ['Жорсткість обличчя', 'Згасання обличчя', 'Розводка обличчя'],
    'values-ur': ['چہرے کی سختی', 'چہرے کا ڈیمپنگ', 'چہرے کا پھیلاؤ'],
    'values-vi': ['Độ cứng mặt', 'Giảm chấn mặt', 'Độ xòe mặt'],
    'values-zh-rCN': ['面部刚度', '面部阻尼', '面部张开度'],
    'values-zh-rTW': ['面部剛度', '面部阻尼', '面部張開度']
}

for locale in locales:
    path = os.path.join('shared', 'res', locale, 'strings.xml')
    if not os.path.exists(path):
        continue
    with open(path, 'r', encoding='utf-8') as f:
        content = f.read()
    
    # Check if facial strings already exist
    if 'bone_facial_stiffness' in content:
        continue
    
    # Find the finger strings and their values
    # Extract the three finger strings
    finger_stiffness = re.search(r'<string name="bone_finger_stiffness">(.*?)</string>', content)
    finger_damping = re.search(r'<string name="bone_finger_damping">(.*?)</string>', content)
    finger_spread = re.search(r'<string name="bone_finger_spread">(.*?)</string>', content)
    
    if finger_stiffness and finger_damping and finger_spread:
        # Derive facial from the mapping
        facial_values_for_locale = facial_values[locale]
        stiffness = facial_values_for_locale[0]
        damping = facial_values_for_locale[1]
        spread = facial_values_for_locale[2]
        
        # Add the facial strings after the finger_spread line
        lines = f'\n    <string name="bone_facial_stiffness">{stiffness}</string>\n    <string name="bone_facial_damping">{damping}</string>\n    <string name="bone_facial_spread">{spread}</string>'
        
        # Replace the finger_spread line with finger_spread + facial lines
        new_content = content.replace(
            f'<string name="bone_finger_spread">{finger_spread.group(1)}</string>',
            f'<string name="bone_finger_spread">{finger_spread.group(1)}</string>{lines}'
        )
        
        with open(path, 'w', encoding='utf-8') as f:
            f.write(new_content)
        print(f"Added facial strings to {locale}")
